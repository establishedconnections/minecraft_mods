package com.quicktoggle.util;

import net.minecraft.network.chat.Component;

/**
 * Shared translation helpers.
 */
public final class TextUtil {
    private TextUtil() {
    }

    /**
     * @param key translation key
     * @return localized component
     */
    public static Component translatable(String key) {
        return Component.translatable(key);
    }

    /**
     * @param key  translation key
     * @param args format arguments
     * @return localized component
     */
    public static Component translatable(String key, Object... args) {
        return Component.translatable(key, args);
    }
}
