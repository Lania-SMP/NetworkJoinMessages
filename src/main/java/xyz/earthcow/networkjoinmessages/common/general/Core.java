package xyz.earthcow.networkjoinmessages.common.general;

import lombok.Getter;
import lombok.val;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreCommandSender;
import xyz.earthcow.networkjoinmessages.common.abstraction.CorePlugin;
import xyz.earthcow.networkjoinmessages.common.commands.CoreFakeCommand;
import xyz.earthcow.networkjoinmessages.common.commands.CoreImportCommand;
import xyz.earthcow.networkjoinmessages.common.commands.CoreReloadCommand;
import xyz.earthcow.networkjoinmessages.common.commands.CoreToggleJoinCommand;
import xyz.earthcow.networkjoinmessages.common.config.ConfigManager;
import xyz.earthcow.networkjoinmessages.common.modules.DiscordWebhookIntegration;
import xyz.earthcow.networkjoinmessages.common.storage.SqlStorage;
import xyz.earthcow.networkjoinmessages.common.storage.impl.H2Storage;
import xyz.earthcow.networkjoinmessages.common.storage.impl.MariaStorage;
import xyz.earthcow.networkjoinmessages.common.util.MessageContext;
import xyz.earthcow.networkjoinmessages.common.util.MessageType;

import java.util.Optional;

public class Core {

    @Getter
    private static Core instance;

    @Getter
    private final CorePlugin plugin;
    @Getter
    private final DiscordWebhookIntegration discordWebhookIntegration;
    @Getter
    private SqlStorage storage;

    public final CoreImportCommand coreImportCommand = new CoreImportCommand();
    public final CoreFakeCommand coreFakeCommand = new CoreFakeCommand();
    public final CoreReloadCommand coreReloadCommand = new CoreReloadCommand();
    public final CoreToggleJoinCommand coreToggleJoinCommand = new CoreToggleJoinCommand();

    public Core(CorePlugin plugin) {
        instance = this;
        this.plugin = plugin;
        this.discordWebhookIntegration = new DiscordWebhookIntegration();
    }

    public void initialize() {
        this.loadConfig();
        this.storage = getStorageInstance();
        this.storage.initConnectionPool();
    }

    private SqlStorage getStorageInstance() {
        val storageType = ConfigManager.getStorageProperties().type();
        return switch (storageType) {
            case H2_FILE -> new H2Storage();
            case MARIA_DB -> new MariaStorage();
        };
    }

    public void loadConfig() {
        ConfigManager.setupConfig(plugin.getCoreLogger(), plugin.getDataFolder());
        TranslationManager.getInstance().initTranslations(plugin.getCoreLogger(), plugin.getDataFolder());

        Storage.getInstance().setUpDefaultValuesFromConfig();
        discordWebhookIntegration.loadVariables();
    }

    /**
     * Used to send a move message.
     *
     * @param type    - The type of event that is silenced.
     * @param context - Context of the message.
     */
    public void silentEvent(MessageType type, MessageContext context) {
        String message;
        switch (type) {
            case NETWORK_SERVER_SWAP:
                message = ConfigManager.getPluginConfig().getString("Messages.Misc.ConsoleSilentMoveEvent")
                        .replace("<to>", context.getServerTo())
                        .replace("<from>", context.getServerFrom());
                break;
            case NETWORK_QUIT:
                message = ConfigManager.getPluginConfig().getString("Messages.Misc.ConsoleSilentQuitEvent");
                break;
            case NETWORK_JOIN:
            case NETWORK_FIRST_JOIN:
                message = ConfigManager.getPluginConfig().getString("Messages.Misc.ConsoleSilentJoinEvent");
                break;
            default:
                return;
        }
        val playerName = Optional.ofNullable(context.getTarget())
                .map(CoreCommandSender::getName)
                .orElse("Unknown");
        message = message.replace("<player>", playerName);
        plugin.getCoreLogger().info(message);
    }

}
