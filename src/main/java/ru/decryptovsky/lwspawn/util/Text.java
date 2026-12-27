package ru.decryptovsky.lwspawn.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.HashMap;
import java.util.Map;

public final class Text {

    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final Map<Character, String> LEGACY = new HashMap<>();

    static {
        LEGACY.put('0', "<black>");
        LEGACY.put('1', "<dark_blue>");
        LEGACY.put('2', "<dark_green>");
        LEGACY.put('3', "<dark_aqua>");
        LEGACY.put('4', "<dark_red>");
        LEGACY.put('5', "<dark_purple>");
        LEGACY.put('6', "<gold>");
        LEGACY.put('7', "<gray>");
        LEGACY.put('8', "<dark_gray>");
        LEGACY.put('9', "<blue>");
        LEGACY.put('a', "<green>");
        LEGACY.put('b', "<aqua>");
        LEGACY.put('c', "<red>");
        LEGACY.put('d', "<light_purple>");
        LEGACY.put('e', "<yellow>");
        LEGACY.put('f', "<white>");
        LEGACY.put('k', "<obfuscated>");
        LEGACY.put('l', "<bold>");
        LEGACY.put('m', "<strikethrough>");
        LEGACY.put('n', "<underlined>");
        LEGACY.put('o', "<italic>");
        LEGACY.put('r', "<reset>");
    }

    private Text() {
    }

    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        return MINI.deserialize(convertLegacy(input));
    }

    public static String gradient(String from, String to, String text) {
        return "<gradient:" + from + ":" + to + ">" + text + "</gradient>";
    }

    public static String plain(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    public static String convertLegacy(String input) {
        if (input.indexOf('&') < 0) {
            return input;
        }

        StringBuilder out = new StringBuilder(input.length() + 16);

        for (int i = 0; i < input.length(); i++) {
            char current = input.charAt(i);

            if (current != '&' || i + 1 >= input.length()) {
                out.append(current);
                continue;
            }

            char next = input.charAt(i + 1);

            if (next == '#' && i + 8 <= input.length()) {
                String hex = input.substring(i + 2, i + 8);
                if (hex.matches("[0-9a-fA-F]{6}")) {
                    out.append("<#").append(hex).append('>');
                    i += 7;
                    continue;
                }
            }

            String tag = LEGACY.get(Character.toLowerCase(next));
            if (tag != null) {
                out.append(tag);
                i++;
                continue;
            }

            out.append(current);
        }

        return out.toString();
    }
}
