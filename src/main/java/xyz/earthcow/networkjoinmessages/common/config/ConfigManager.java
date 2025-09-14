package xyz.earthcow.networkjoinmessages.common.config;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.block.implementation.Section;
import dev.dejvokep.boostedyaml.dvs.versioning.BasicVersioning;
import dev.dejvokep.boostedyaml.settings.dumper.DumperSettings;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import dev.dejvokep.boostedyaml.settings.updater.UpdaterSettings;
import lombok.Getter;
import lombok.val;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreLogger;
import xyz.earthcow.networkjoinmessages.common.general.Core;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class ConfigManager {

    private static YamlDocument config;

    @Getter
    private static YamlDocument discordConfig;

    @Getter
    private static Locale defaultLocale;
    @Getter
    private static boolean debugEnabled;
    @Getter
    private static StorageProperties storageProperties;

    public static void setupConfig(CoreLogger logger, File dataFolder) {
        logger.info("Attempting to load config files...");
        try {
            config = YamlDocument.create(new File(dataFolder, "config.yml"),
                    Core.getInstance().getClass().getClassLoader().getResourceAsStream("config.yml"), GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build(), DumperSettings.DEFAULT,
                    UpdaterSettings.builder().setVersioning(new BasicVersioning("config-version"))
                            .setOptionSorting(UpdaterSettings.OptionSorting.SORT_BY_DEFAULTS).build());

            config.update();
            config.save();

            discordConfig = YamlDocument.create(new File(dataFolder, "discord.yml"),
                    Core.getInstance().getClass().getClassLoader().getResourceAsStream("discord.yml"), GeneralSettings.DEFAULT,
                    LoaderSettings.builder().setAutoUpdate(true).build(), DumperSettings.DEFAULT,
                    UpdaterSettings.builder().setVersioning(new BasicVersioning("config-version"))
                            .setOptionSorting(UpdaterSettings.OptionSorting.SORT_BY_DEFAULTS).build());

            discordConfig.update();
            discordConfig.save();
        } catch (IOException e) {
            logger.severe(
                    "Could not create/load plugin config, disabling! Additional info: "
                            + e);
            // TODO ADD CORE DISABLE PLUGIN IMPORTANT!!!!!
            return;
        }

        logger.info("Successfully loaded all plugin config files!");
    }

    public static Locale parseLocale(CoreLogger logger, String str) {
        if (str == null || str.isEmpty()) {
            logger.warn("DefaultLocale not specified. Falling back to en_US.");
            return Locale.ENGLISH;
        }

        val parts = str.split("_", -1);
        return switch (parts.length) {
            case 1 -> Locale.of(parts[0]);
            case 2 -> Locale.of(parts[0], parts[1]);
            case 3 -> Locale.of(parts[0], parts[1], parts[2]);
            default -> {
                logger.warn("DefaultLocale contains invalid locale format. Falling back to en_US.");
                yield Locale.ENGLISH;
            }
        };
    }

    private static void parseConfig(CoreLogger logger) {
        val settingSection = config.getSection("Settings");
        defaultLocale = parseLocale(logger, settingSection.getString("DefaultLocale"));
        debugEnabled = settingSection.getBoolean("DebugEnabled");
        storageProperties = parseStorageProperties();
    }

    private static StorageProperties parseStorageProperties() {
        val section = config.getSection("database");
        val fileName = String.format("./%s/%s",
                Core.getInstance().getPlugin().getDataFolder().getPath(),
                section.getString("fileName"));
        return new StorageProperties(
                StorageType.valueOf(section.getString("type")),
                section.getString("host"),
                section.getInt("port"),
                section.getString("database"),
                section.getString("user"),
                section.getString("password"),
                section.getString("params"),
                section.getString("tableName"),
                section.getBoolean("createTable"),
                fileName,
                section.getInt("maxPoolSize"),
                section.getInt("minIdle"),
                section.getLong("connectionTimeout"),
                section.getLong("idleTimeout"),
                section.getLong("maxLifetime"),
                section.getInt("prepStmtCacheSize"),
                section.getInt("prepStmtCacheSqlLimit")
        );
    }

    public static YamlDocument getPluginConfig() {
        return config;
    }

    public static void savePluginConfig() {
        try {
            config.save();
        } catch (IOException e) {
            // TODO LOG THIS BRUHHH DevPluginBukkit.getInstance().getLogger().severe("Failed to save configuration file!");
        }
    }

    public static void saveDiscordConfig() {
        try {
            discordConfig.save();
        } catch (IOException e) {
            // TODO LOG THIS BRUHHH DevPluginBukkit.getInstance().getLogger().severe("Failed to save configuration file!");
        }
    }

}