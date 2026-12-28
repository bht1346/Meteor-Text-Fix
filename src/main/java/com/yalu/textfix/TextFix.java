package com.yalu.textfix;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TextFix implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("textfix");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[MeteorTextFix] Loaded. Universal CJK glyph display patch is active.");
    }
}
