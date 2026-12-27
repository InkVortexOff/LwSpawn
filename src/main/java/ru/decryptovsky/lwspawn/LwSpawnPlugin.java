package ru.decryptovsky.lwspawn;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;
import ru.decryptovsky.lwspawn.command.SetSpawnCommand;
import ru.decryptovsky.lwspawn.command.SpawnCommand;
import ru.decryptovsky.lwspawn.command.SpawnReloadCommand;
import ru.decryptovsky.lwspawn.listener.SpawnListener;
import ru.decryptovsky.lwspawn.util.Messages;
import ru.decryptovsky.lwspawn.util.Settings;
import ru.decryptovsky.lwspawn.util.TeleportService;
import ru.decryptovsky.lwspawn.util.Text;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class LwSpawnPlugin extends JavaPlugin {

    private static final String GRADIENT_FROM = "#22D3EE";
    private static final String GRADIENT_TO = "#A855F7";

    private static final List<String> BANNER = List.of(
            "█     █   █ █████ ████   ███  █   █ █   █",
            "█     █   █ █     █   █ █   █ █   █ ██  █",
            "█     █ █ █ █████ ████  █████ █ █ █ █ █ █",
            "█     ██ ██     █ █     █   █ ██ ██ █  ██",
            "█████ █   █ █████ █     █   █ █   █ █   █"
    );

    private static final String SHUTDOWN_MESSAGE =
            "<gray>⎰ <gradient:#22D3EE:#A855F7><bold>LwSpawn</bold></gradient> <gray>⎱</gray> <red>● Плагин успешно деактивирован!</red>";

    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    private Settings settings;
    private Messages messages;
    private SpawnManager spawns;
    private TeleportService teleports;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        migrateConfig();

        settings = new Settings(this);
        settings.reload();
        messages = new Messages(this);

        spawns = new SpawnManager(this);
        spawns.load();

        teleports = new TeleportService(this);

        register("spawn", new SpawnCommand(this));
        register("setspawn", new SetSpawnCommand(this));
        register("spawnreload", new SpawnReloadCommand(this));

        getServer().getPluginManager().registerEvents(new SpawnListener(this), this);

        checkCommandConflicts();
        getServer().getScheduler().runTaskLater(this, this::checkCommandConflicts, 1L);
        printStartup();
    }

    @Override
    public void onDisable() {
        if (teleports != null) {
            teleports.cancelAll();
        }

        getServer().getConsoleSender().sendMessage(miniMessage.deserialize(SHUTDOWN_MESSAGE));
    }

    public void reloadPlugin() {
        reloadConfig();
        settings.reload();
        spawns.load();
    }

    private void register(String name, CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Команда /" + name + " не зарегистрирована в plugin.yml");
            return;
        }
        command.setExecutor(executor);
        if (executor instanceof TabExecutor tabExecutor) {
            command.setTabCompleter(tabExecutor);
        }
    }

    private void migrateConfig() {
        try (InputStream stream = getResource("config.yml")) {
            if (stream == null) {
                return;
            }

            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));

            boolean changed = false;

            for (String key : defaults.getKeys(true)) {
                if (defaults.isConfigurationSection(key) || getConfig().isSet(key)) {
                    continue;
                }

                getConfig().set(key, defaults.get(key));
                changed = true;
            }

            if (changed) {
                saveConfig();
            }
        } catch (IOException exception) {
            getLogger().warning("Не удалось дополнить config.yml новыми ключами: " + exception.getMessage());
        }
    }

    private void checkCommandConflicts() {
        CommandMap commandMap = Bukkit.getCommandMap();

        for (String label : List.of("spawn", "setspawn")) {
            Command command = commandMap.getCommand(label);
            if (!(command instanceof PluginCommand pluginCommand) || pluginCommand.getPlugin() == this) {
                continue;
            }

            String owner = pluginCommand.getPlugin().getName();
            String fallback = label.equals("spawn") ? "/lwspawn" : "/lwspawnreload";

            getLogger().warning("Команда /" + label + " уже занята плагином " + owner
                    + ". Используйте " + fallback + " или уберите конфликтующий плагин.");

            getServer().getConsoleSender().sendMessage(Text.parse(
                    "<gray>⎰ <gradient:" + GRADIENT_FROM + ":" + GRADIENT_TO
                            + "><bold>LwSpawn</bold></gradient> <gray>⎱</gray> <red>● Конфликт: <white>/"
                            + label + "</white> перехвачена плагином <white>" + owner
                            + "</white>, используй <white>" + fallback + "</white>"));
        }
    }

    private void printStartup() {
        List<String> lines = new ArrayList<>();

        for (String line : BANNER) {
            lines.add(Text.gradient(GRADIENT_FROM, GRADIENT_TO, line));
        }

        lines.add("");
        lines.add(info("<green>● Плагин был успешно активирован!</green>"));
        lines.add(info("<aqua>● Разработчик: decryptovsky</aqua>"));
        lines.add(info("<yellow>● Версия плагина: " + getPluginMeta().getVersion() + "</yellow>"));
        lines.add(info("<light_purple>● Загружено спавнов: <white>" + spawns.size() + "</white></light_purple>"));
        lines.add(info("<light_purple>● LuckPerms: " + luckPermsStatus() + "</light_purple>"));
        lines.add(info("<light_purple>● Телепорт: <white>" + settings.warmupSeconds
                + " сек</white>, кулдаун: <white>" + settings.cooldownSeconds + " сек</white></light_purple>"));

        for (String line : lines) {
            getServer().getConsoleSender().sendMessage(miniMessage.deserialize(line));
        }
    }

    private String luckPermsStatus() {
        if (getServer().getPluginManager().getPlugin("LuckPerms") != null) {
            return "<green>подключён</green>";
        }
        return "<gray>не найден, работают стандартные права</gray>";
    }

    private String info(String text) {
        return "<gray>⎰ <gradient:" + GRADIENT_FROM + ":" + GRADIENT_TO
                + "><bold>LwSpawn</bold></gradient> <gray>⎱</gray> " + text;
    }

    public boolean hasPermission(CommandSender sender, String node, boolean defaultValue) {
        if (!(sender instanceof Player player)) {
            return true;
        }

        if (settings.opBypass && player.isOp()) {
            return true;
        }

        if (!settings.permissionFallback) {
            return player.hasPermission(node);
        }

        if (player.isPermissionSet(node)) {
            return player.hasPermission(node);
        }

        return defaultValue;
    }

    public Settings settings() {
        return settings;
    }

    public Messages messages() {
        return messages;
    }

    public SpawnManager spawns() {
        return spawns;
    }

    public TeleportService teleports() {
        return teleports;
    }
}
