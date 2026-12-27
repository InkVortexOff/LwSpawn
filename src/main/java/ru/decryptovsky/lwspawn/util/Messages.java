package ru.decryptovsky.lwspawn.util;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import ru.decryptovsky.lwspawn.LwSpawnPlugin;

public final class Messages {

    private final LwSpawnPlugin plugin;

    public Messages(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    private FileConfiguration config() {
        return plugin.getConfig();
    }

    public String raw(String path) {
        String value = config().getString("messages." + path);
        return value == null ? "<red>Отсутствует сообщение: " + path : value;
    }

    public Component prefix() {
        return Text.parse(raw("prefix"));
    }

    public Component plain(String path, String... placeholders) {
        return Text.parse(fill(raw(path), placeholders));
    }

    public Component prefixed(String path, String... placeholders) {
        return prefix().append(Text.parse(fill(raw(path), placeholders)));
    }

    public void send(CommandSender sender, String path, String... placeholders) {
        sender.sendMessage(prefixed(path, placeholders));
    }

    private static String fill(String text, String... placeholders) {
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            String value = placeholders[i + 1];
            text = text.replace("%" + placeholders[i] + "%", value == null ? "" : value);
        }
        return text;
    }
}
