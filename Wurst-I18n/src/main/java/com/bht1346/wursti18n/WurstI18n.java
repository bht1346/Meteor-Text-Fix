package com.bht1346.wursti18n;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * 加载 Wurst 设置项的中文映射表。
 * 映射表为 JSON 对象：键是 Wurst 源码中的英文原文，值是中文。
 */
public final class WurstI18n {
    private static final Map<String, String> NAMES;
    private static final Map<String, String> DESCRIPTIONS;

    static {
        NAMES = Collections.unmodifiableMap(load("/assets/wursti18n/settings_names.json"));
        DESCRIPTIONS = Collections.unmodifiableMap(load("/assets/wursti18n/settings_descriptions.json"));
    }

    private WurstI18n() {}

    private static Map<String, String> load(String resource) {
        Map<String, String> map = new HashMap<>();
        try (InputStream in = WurstI18n.class.getResourceAsStream(resource)) {
            if (in == null) return map;
            JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            if (!root.isJsonObject()) return map;
            JsonObject obj = root.getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                if (e.getValue().isJsonPrimitive()) {
                    String value = e.getValue().getAsString();
                    if (!value.isEmpty()) map.put(e.getKey(), value);
                }
            }
        } catch (IOException | RuntimeException ignored) {
        }
        return map;
    }

    public static String translateName(String english) {
        return english == null ? null : NAMES.getOrDefault(english, english);
    }

    /** 返回 null 表示该描述没有对应中文，保持原样。 */
    public static String translateDescription(String english) {
        return english == null ? null : DESCRIPTIONS.get(english);
    }
}
