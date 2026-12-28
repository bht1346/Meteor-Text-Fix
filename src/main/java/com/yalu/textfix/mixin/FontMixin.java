package com.yalu.textfix.mixin;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import meteordevelopment.meteorclient.renderer.Texture;
import meteordevelopment.meteorclient.renderer.text.Font;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.stb.STBTTPackContext;
import org.lwjgl.stb.STBTTPackRange;
import org.lwjgl.stb.STBTTPackedchar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Version-independent CJK glyph fix for Meteor's Font.
 *
 * Why this exists: translation addons pack 20000+ contiguous CJK codepoints into
 * the font atlas. On large font heights (e.g. 81 for name tags) stbtt_PackFontRanges
 * fails and zeroes out every glyph rectangle, so only punctuation/latin survives:
 * names get truncated to a few characters, distance/mode/health numbers vanish.
 *
 * This mixin deliberately avoids touching the original constructor's constants,
 * cdata variable or packRange.flip() call, so it never conflicts with any
 * translation addon's own FontMixin regardless of Meteor/MC version.
 * Instead it rebuilds the atlas with a compact, prioritized codepoint table
 * right after the constructor returns, and uploads it to the existing texture.
 */
@Mixin(value = Font.class, remap = false)
public abstract class FontMixin {
    private static final int CJK_KEY_BASE = 0x100000;

    @Shadow @Final public Texture texture;
    @Shadow private Int2ObjectOpenHashMap<Object> charMap;

    @Unique private ByteBuffer textfix$fontBuffer;
    @Unique private int textfix$fontHeight;

    @Unique private static int[] textfix$codepoints;
    @Unique private static Constructor<?> textfix$charDataCtor;
    @Unique private static boolean textfix$charDataCtorResolved;

    @Inject(method = "<init>", at = @At("HEAD"), require = 0)
    private void textfix$captureArgs(ByteBuffer buffer, int height, CallbackInfo ci) {
        textfix$fontBuffer = buffer;
        textfix$fontHeight = height;
    }

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void textfix$rebuildAtlas(CallbackInfo ci) {
        ByteBuffer fontBuffer = textfix$fontBuffer;
        textfix$fontBuffer = null;
        if (fontBuffer == null || texture == null || charMap == null) return;

        int atlas = texture.getWidth();
        int texHeight = texture.getHeight();
        if (atlas != texHeight || atlas < 1024 || atlas > 16384) return;

        int[] all = textfix$loadCodepoints();
        if (all.length == 0) return;

        int fontHeight = textfix$fontHeight > 0 ? textfix$fontHeight : 18;
        int limit = all.length;
        int[] attempts = {all.length, 6000, 4500, 3200, 2200, 1400, 800, 400};

        for (int attempt : attempts) {
            if (attempt > limit) continue;
            limit = attempt;
            Int2ObjectOpenHashMap<Object> rebuilt = textfix$pack(fontBuffer, atlas, fontHeight, all, limit);
            if (rebuilt == null) continue;

            charMap.clear();
            charMap.putAll(rebuilt);
            texture.upload(textfix$lastBitmap);
            return;
        }
    }

    @Unique private static ByteBuffer textfix$lastBitmap;

    /** Returns a complete new charMap on success, or null if stbtt packing failed. */
    @Unique
    private static Int2ObjectOpenHashMap<Object> textfix$pack(ByteBuffer fontBuffer, int atlas, int fontHeight, int[] all, int limit) {
        if (!textfix$ensureCharDataCtor()) return null;

        int[] cps = new int[limit];
        System.arraycopy(all, 0, cps, 0, limit);

        IntBuffer cjkBuffer = BufferUtils.createIntBuffer(limit);
        cjkBuffer.put(cps).flip();

        STBTTPackedchar.Buffer[] cdata = {
            STBTTPackedchar.create(95),
            STBTTPackedchar.create(96),
            STBTTPackedchar.create(128),
            STBTTPackedchar.create(144),
            STBTTPackedchar.create(256),
            STBTTPackedchar.create(1),
            STBTTPackedchar.create(limit)
        };
        int cjkIndex = cdata.length - 1;

        STBTTPackRange.Buffer packRange = STBTTPackRange.create(cdata.length);
        packRange.put(STBTTPackRange.create().set(fontHeight, 32, null, 95, cdata[0], (byte) 2, (byte) 2));
        packRange.put(STBTTPackRange.create().set(fontHeight, 160, null, 96, cdata[1], (byte) 2, (byte) 2));
        packRange.put(STBTTPackRange.create().set(fontHeight, 256, null, 128, cdata[2], (byte) 2, (byte) 2));
        packRange.put(STBTTPackRange.create().set(fontHeight, 880, null, 144, cdata[3], (byte) 2, (byte) 2));
        packRange.put(STBTTPackRange.create().set(fontHeight, 1024, null, 256, cdata[4], (byte) 2, (byte) 2));
        packRange.put(STBTTPackRange.create().set(fontHeight, 8734, null, 1, cdata[5], (byte) 2, (byte) 2));
        packRange.put(STBTTPackRange.create().set(fontHeight, CJK_KEY_BASE, cjkBuffer, limit, cdata[cjkIndex], (byte) 2, (byte) 2));
        packRange.flip();

        ByteBuffer bitmap = BufferUtils.createByteBuffer(atlas * atlas);
        STBTTPackContext packContext = STBTTPackContext.create();
        try {
            if (!STBTruetype.stbtt_PackBegin(packContext, bitmap, atlas, atlas, 0, 1)) return null;
            boolean result = STBTruetype.stbtt_PackFontRanges(packContext, fontBuffer, 0, packRange);
            STBTruetype.stbtt_PackEnd(packContext);
            if (!result) return null;

            float ipw = 1f / atlas;
            float iph = 1f / atlas;
            Int2ObjectOpenHashMap<Object> map = new Int2ObjectOpenHashMap<>();

            for (int i = 0; i < packRange.limit(); i++) {
                STBTTPackedchar.Buffer cbuf = cdata[i];
                int offset = packRange.get(i).first_unicode_codepoint_in_range();
                for (int j = 0; j < cbuf.capacity(); j++) {
                    STBTTPackedchar packedChar = cbuf.get(j);
                    int cp = (i == cjkIndex) ? cps[j] : (j + offset);
                    Object charData = textfix$newCharData(
                        packedChar.xoff(), packedChar.yoff(), packedChar.xoff2(), packedChar.yoff2(),
                        packedChar.x0() * ipw, packedChar.y0() * iph,
                        packedChar.x1() * ipw, packedChar.y1() * iph,
                        packedChar.xadvance()
                    );
                    if (charData == null) return null;
                    map.put(cp, charData);
                }
            }

            textfix$lastBitmap = bitmap;
            return map;
        } catch (Throwable t) {
            t.printStackTrace();
            return null;
        }
    }

    @Unique
    private static boolean textfix$ensureCharDataCtor() {
        if (textfix$charDataCtorResolved) return textfix$charDataCtor != null;
        textfix$charDataCtorResolved = true;
        try {
            Class<?> cls = Class.forName("meteordevelopment.meteorclient.renderer.text.Font$CharData", false, Font.class.getClassLoader());
            textfix$charDataCtor = cls.getDeclaredConstructor(
                float.class, float.class, float.class, float.class,
                float.class, float.class, float.class, float.class, float.class
            );
            textfix$charDataCtor.setAccessible(true);
        } catch (Throwable t) {
            textfix$charDataCtor = null;
        }
        return textfix$charDataCtor != null;
    }

    @Unique
    private static Object textfix$newCharData(
        float x0, float y0, float x1, float y1,
        float u0, float v0, float u1, float v1, float xAdvance
    ) {
        try {
            return textfix$charDataCtor.newInstance(x0, y0, x1, y1, u0, v0, u1, v1, xAdvance);
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static synchronized int[] textfix$loadCodepoints() {
        if (textfix$codepoints != null) return textfix$codepoints;

        try (InputStream in = FontMixin.class.getResourceAsStream("/assets/textfix/cjk-codepoints.txt")) {
            if (in == null) {
                textfix$codepoints = new int[0];
                return textfix$codepoints;
            }

            int[] parsed = new int[8192];
            int count = 0;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    for (String token : line.split(",")) {
                        int cp = Integer.parseInt(token.trim());
                        if (count == parsed.length) {
                            int[] grown = new int[parsed.length * 2];
                            System.arraycopy(parsed, 0, grown, 0, count);
                            parsed = grown;
                        }
                        parsed[count++] = cp;
                    }
                }
            }

            int[] result = new int[count];
            System.arraycopy(parsed, 0, result, 0, count);
            textfix$codepoints = result;
        } catch (Exception e) {
            e.printStackTrace();
            textfix$codepoints = new int[0];
        }

        return textfix$codepoints;
    }
}
