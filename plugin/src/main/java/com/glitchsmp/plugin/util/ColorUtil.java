package com.glitchsmp.plugin.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;


public final class ColorUtil {


    public static final String SECTION = String.valueOf((char) (0x80 + 0x27));

    private static final LegacyComponentSerializer AMPERSAND =
            LegacyComponentSerializer.legacyAmpersand();

    private ColorUtil() {
    }


    public static String section() {
        return SECTION;
    }


    public static String glyph(int codePoint) {
        return String.valueOf((char) codePoint);
    }


    public static String color(String text) {
        if (text == null) {
            return null;
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }


    public static Component component(String text) {
        if (text == null) {
            return Component.empty();
        }
        return AMPERSAND.deserialize(text);
    }
}
