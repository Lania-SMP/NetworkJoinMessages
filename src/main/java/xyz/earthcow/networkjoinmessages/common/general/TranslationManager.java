package xyz.earthcow.networkjoinmessages.common.general;

import dev.dejvokep.boostedyaml.YamlDocument;
import dev.dejvokep.boostedyaml.dvs.versioning.BasicVersioning;
import dev.dejvokep.boostedyaml.settings.dumper.DumperSettings;
import dev.dejvokep.boostedyaml.settings.general.GeneralSettings;
import dev.dejvokep.boostedyaml.settings.loader.LoaderSettings;
import dev.dejvokep.boostedyaml.settings.updater.UpdaterSettings;
import lombok.val;
import org.jetbrains.annotations.Nullable;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreCommandSender;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreLogger;
import xyz.earthcow.networkjoinmessages.common.config.ConfigManager;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class TranslationManager {

    private static TranslationManager translationManager;

    public static TranslationManager getInstance() {
        if (translationManager == null) {
            translationManager = new TranslationManager();
        }
        return translationManager;
    }

    private static final String VERSIONING_FIELD = "revision";

    private static final Locale[] DEFAULT_LOCALES = {
            Locale.forLanguageTag("en-US"),
            Locale.forLanguageTag("ru-RU")
    };

    // Locale -> Translation
    private final Map<Locale, Translation> translations = new HashMap<>();

    public void initTranslations(CoreLogger logger, File dataFolder) {
        logger.info("Attempting to load config files...");

        val translationsFolder = new File(dataFolder, "translations");
        if (!translationsFolder.exists() && !translationsFolder.mkdir()) {
            logger.warn("Failed to create translations folder.");
        }
        val translationFiles = Optional.ofNullable(translationsFolder.listFiles()).orElseGet(() ->
                Arrays.stream(DEFAULT_LOCALES).map(locale -> new File(translationsFolder, locale.toString() + ".yml")).toArray(File[]::new)
        );

        val loaderSettings = LoaderSettings.builder()
                .setAutoUpdate(true)
                .build();
        val updaterSettings = UpdaterSettings.builder()
                .setVersioning(new BasicVersioning(VERSIONING_FIELD))
                .setOptionSorting(UpdaterSettings.OptionSorting.SORT_BY_DEFAULTS)
                .build();

        for (val translationFile : translationFiles) {
            try {
                val defaultFileName = "translations/" + translationFile.getName();
                val inputStream = getClass().getResourceAsStream(defaultFileName);
                if (inputStream == null) {
                    throw new IOException("file not found");
                }

                val document = YamlDocument.create(translationFile,
                        inputStream, GeneralSettings.DEFAULT,
                        loaderSettings, DumperSettings.DEFAULT,
                        updaterSettings);
                document.update();
                document.save();
                val locale = Locale.of(translationFile.getName().replace(".yml", ""));
                translations.put(locale, parseTranslation(document));
            } catch (IOException e) {
                logger.error("Failed to load translation file: translations/" + translationFile.getName(), e);
                return;
            }
        }

        logger.info("Successfully loaded all plugin config files!");
    }

//    private void registerTranslationStore() {
//        val store = TranslationStore.messageFormat(Key.key("networkjoinmessages:general"));
//
//        for (val entry : translations.entrySet()) {
//            val locale = entry.getKey();
//            val val = entry.getValue();
//            store.register("network.join", locale, new MessageFormat(val.getNetworkJoin().getStaticMessage()));
//            store.register("network.join.first", locale, new MessageFormat(val.getNetworkFirstJoin().getStaticMessage()));
//            store.register("network.leave", locale, new MessageFormat(val.getNetworkLeave().getStaticMessage()));
//            store.register("network.swap", locale, new MessageFormat(val.getServerSwap().getStaticMessage()));
//
//            for (val srv : val.getServerDisplayNames().entrySet()) {
//                val srvName = srv.getKey();
//                val srvDisplayName = srv.getValue();
//                store.register("server." + srvName + ".name", locale, new MessageFormat(srvDisplayName));
//            }
//        }
//
//        GlobalTranslator.translator().addSource(store);
//    }

    private Translation parseTranslation(YamlDocument document) {
        val messageSection = document.getSection("messages");

        val swapServerMessage = messageSection.getString("swap-server-message", "");
        val firstJoinNetworkMessage = messageSection.getString("first-join-network-message", "");
        val joinNetworkMessage = messageSection.getString("join-network-message", "");
        val leaveNetworkMessage = messageSection.getString("leave-network-message", "");

        val swapMessages = messageSection.getStringList("swap-server-messages");
        val firstJoinMessages = messageSection.getStringList("first-join-network-messages");
        val joinMessages = messageSection.getStringList("join-network-messages");
        val leaveMessages = messageSection.getStringList("leave-network-messages");

        val serverNames = new HashMap<String, String>();
        val serverSection = document.getSection("servers");
        for (val serverKey : serverSection.getRoutesAsStrings(false)) {
            serverNames.put(serverKey.toLowerCase(), serverSection.getString(serverKey, serverKey));
        }

        return Translation.builder()
                .serverSwap(RandomizedTranslationField.builder()
                        .staticMessage(swapServerMessage)
                        .options(swapMessages)
                        .build())
                .networkFirstJoin(RandomizedTranslationField.builder()
                        .staticMessage(firstJoinNetworkMessage)
                        .options(firstJoinMessages)
                        .build())
                .networkJoin(RandomizedTranslationField.builder()
                        .staticMessage(joinNetworkMessage)
                        .options(joinMessages)
                        .build())
                .networkLeave(RandomizedTranslationField.builder()
                        .staticMessage(leaveNetworkMessage)
                        .options(leaveMessages)
                        .build())
                .serverDisplayNames(serverNames)
                .build();
    }

    private Locale getValidLocale(@Nullable Locale locale) {
        if (locale == null || !translations.containsKey(locale)) {
            val localeFromCfg = ConfigManager.getDefaultLocale();
            val firstExistingLocale = DEFAULT_LOCALES[0];
            if (translations.containsKey(localeFromCfg)) {
                return localeFromCfg;
            }
            return firstExistingLocale;
        }
        return locale;
    }

    public Translation getTranslation(@Nullable CoreCommandSender sender) {
        if (sender == null) {
            return getTranslation((Locale) null);
        }
        return getTranslation(sender.getEffectiveLocale());
    }

    public Translation getTranslation(@Nullable Locale locale) {
        val validLocale = getValidLocale(locale);
        return translations.get(validLocale);
    }

}
