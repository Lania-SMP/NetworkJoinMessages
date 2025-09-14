package xyz.earthcow.networkjoinmessages.common.util;

import lombok.val;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.william278.papiproxybridge.api.PlaceholderAPI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreBackendServer;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreCommandSender;
import xyz.earthcow.networkjoinmessages.common.abstraction.CorePlayer;
import xyz.earthcow.networkjoinmessages.common.config.ConfigManager;
import xyz.earthcow.networkjoinmessages.common.general.Core;
import xyz.earthcow.networkjoinmessages.common.general.Storage;
import xyz.earthcow.networkjoinmessages.common.general.TranslationManager;
import xyz.earthcow.networkjoinmessages.common.modules.MiniPlaceholdersHook;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageHandler {

    private static MessageHandler instance;
    private static final MiniMessage miniMessage = MiniMessage.miniMessage();
    private static final Pattern essentialsPattern = Pattern.compile("§x(§[0-9a-fA-F]){6}");

    private LuckPerms luckPerms = null;
    private PlaceholderAPI placeholderAPI = null;
    private static MiniPlaceholdersHook miniPlaceholders = null;

    public static MessageHandler getInstance() {
        if (instance == null) {
            instance = new MessageHandler();
        }
        return instance;
    }

    private static String translateLegacyCodes(String str) {
        str = replaceEssentialsColorCodes(str);
        return str
                .replace('§', '&')
                .replace("&0", convertToTag(NamedTextColor.BLACK.asHexString()))
                .replace("&1", convertToTag(NamedTextColor.DARK_BLUE.asHexString()))
                .replace("&2", convertToTag(NamedTextColor.DARK_GREEN.asHexString()))
                .replace("&3", convertToTag(NamedTextColor.DARK_AQUA.asHexString()))
                .replace("&4", convertToTag(NamedTextColor.DARK_RED.asHexString()))
                .replace("&5", convertToTag(NamedTextColor.DARK_PURPLE.asHexString()))
                .replace("&6", convertToTag(NamedTextColor.GOLD.asHexString()))
                .replace("&7", convertToTag(NamedTextColor.GRAY.asHexString()))
                .replace("&8", convertToTag(NamedTextColor.DARK_GRAY.asHexString()))
                .replace("&9", convertToTag(NamedTextColor.BLUE.asHexString()))
                .replace("&a", convertToTag(NamedTextColor.GREEN.asHexString()))
                .replace("&b", convertToTag(NamedTextColor.AQUA.asHexString()))
                .replace("&c", convertToTag(NamedTextColor.RED.asHexString()))
                .replace("&d", convertToTag(NamedTextColor.LIGHT_PURPLE.asHexString()))
                .replace("&e", convertToTag(NamedTextColor.YELLOW.asHexString()))
                .replace("&f", convertToTag(NamedTextColor.WHITE.asHexString()))
                .replace("&k", convertToTag("obfuscated"))
                .replace("&l", convertToTag("bold"))
                .replace("&m", convertToTag("strikethrough"))
                .replace("&n", convertToTag("underlined"))
                .replace("&o", convertToTag("italic"))
                .replace("&r", convertToTag("reset"))
                .replace("\\n", convertToTag("newline"))

                // "&#FFC0CBHello! -> <#FFC0CB>Hello!
                .replaceAll("&#([A-Fa-f0-9]{6})", "<#$1>");
    }

    private static String replaceEssentialsColorCodes(String str) {
        // "§x§f§b§6§3§f§5Hello!" -> "&#fb63f5Hello!"
        Matcher matcher = essentialsPattern.matcher(str);

        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String hexColor = matcher.group(0)
                    .replace("§x", "")
                    .replace("§", "");
            matcher.appendReplacement(result, "&#" + hexColor);
        }

        matcher.appendTail(result);

        return result.toString();
    }

    private static String convertToTag(String str) {
        return "<" + str + ">";
    }

    public static Component deserialize(String str, Collection<TagResolver> dynamicTags) {
        return deserialize(str, dynamicTags, null);
    }

    public static Component deserialize(String str, Collection<TagResolver> dynamicTags, CoreCommandSender parseTarget) {
        val msg = translateLegacyCodes(str);
        if (miniPlaceholders == null) {
            return miniMessage.deserialize(msg, dynamicTags.toArray(new TagResolver[0]));
        }

        if (!(parseTarget instanceof CorePlayer player)) {
            dynamicTags.add(miniPlaceholders.getGlobalResolver());
            return miniMessage.deserialize(msg, dynamicTags.toArray(new TagResolver[0]));
        }

        dynamicTags.addAll(List.of(miniPlaceholders.getAudienceResolver(), miniPlaceholders.getGlobalResolver()));
        return miniMessage.deserialize(msg, player.getAudience(), dynamicTags.toArray(new TagResolver[0]));
    }

    public static String serialize(Component component) {
        return miniMessage.serialize(component);
    }

    public MessageHandler() {
        try {
            luckPerms = LuckPermsProvider.get();
            log("Successfully hooked into LuckPerms!");
        } catch (IllegalStateException | NoClassDefFoundError e) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .warn("Could not find LuckPerms. Corresponding placeholders will be unavailable.");
        }

        try {
            placeholderAPI = PlaceholderAPI.createInstance();
            log("Successfully hooked into PAPIProxyBridge!");
        } catch (NoClassDefFoundError e) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .warn("Could not find PAPIProxyBridge. Corresponding placeholders will be unavailable.");
        }

        if (Core.getInstance().getPlugin().isPluginLoaded("MiniPlaceholders")) {
            miniPlaceholders = new MiniPlaceholdersHook();
            log("Successfully hooked into MiniPlaceholders!");
        }
    }

    public static String sanitize(String str, Collection<TagResolver> dynamicTags) {
        return stripColor(deserialize(str, dynamicTags));
    }

    public static String stripColor(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    public void parsePlaceholdersAndThen(@NotNull String message,
                                         @NotNull Collection<TagResolver> dynamicTags,
                                         @NotNull CorePlayer parseTarget,
                                         Consumer<String> then) {

        if (miniPlaceholders != null) {
            message = serialize(deserialize(message, dynamicTags, parseTarget));
        }

        if (placeholderAPI != null) {
            placeholderAPI.formatPlaceholders(message, parseTarget.getUniqueId()).thenAccept(then);
        } else {
            then.accept(message);
        }
    }

    /**
     * Sends a message to the specified command sender.
     * Parses PAPI and MiniPlaceholders against the specified parse target
     * Designed for broadcast messages.
     *
     * @param receiver The CoreCommandSender that will receive the message
     * @param type     The message to be sent
     * @param context  The CorePlayer that will be the target for PAPI and
     *                 MiniPlaceholders
     */
    public void sendMessage(CoreCommandSender receiver, MessageType type, MessageContext context) {
        val target = context.getTarget();
        val translation = TranslationManager.getInstance().getTranslation(context.getTarget());
        val silentPrefix = context.isSilent() ? translation.getSilentPrefix() : "";
        val text = translation.getMessageByKey(type);
        val tags = getTagResolversByMessageKey(type, context);

        if (target instanceof CorePlayer player) {
            parsePlaceholdersAndThen(silentPrefix + text, tags, player,
                    formatted -> receiver.sendMessage(deserialize(formatted, List.of())));
        } else {
            receiver.sendMessage(deserialize(text, tags));
        }
    }

    /**
     * Send a message globally, based on the players current server.
     *
     * @param type    - What type of message should be sent (switch/join/leave)
     * @param context - The player to fetch the server from.
     */
    public void broadcastMessage(MessageType type, MessageContext context) {
        val targetName = Optional.ofNullable(context.getTarget()).map(CoreCommandSender::getName).orElse("");
        val currentServer = context.getTarget() instanceof CorePlayer player ? player.getCurrentServer() : null;

        if (currentServer == null) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .warn("Broadcast message of type: '" + type + "' for player: " + targetName
                            + " failed to parse server name placeholders as " + targetName
                            + "'s current server returned null.");
        }

        val to = context.getServerTo();
        val from = Optional.ofNullable(currentServer)
                .map(CoreBackendServer::getName)
                .orElse("???");

        val receivers = switch (type) {
            case NETWORK_SERVER_SWAP -> Storage.getInstance().getSwitchMessageReceivers(to, from);
            case NETWORK_FIRST_JOIN -> Storage.getInstance().getFirstJoinMessageReceivers(from);
            case NETWORK_JOIN -> Storage.getInstance().getJoinMessageReceivers(from);
            case NETWORK_QUIT -> Storage.getInstance().getLeaveMessageReceivers(from);
            default -> Core.getInstance().getPlugin().getAllPlayers();
        };

        // Send message to console
        sendMessage(Core.getInstance().getPlugin().getConsole(), type, context);

        val ignorePlayers = Storage.getInstance().getIgnorePlayers(type);
        ignorePlayers.addAll(Storage.getInstance().getIgnoredServerPlayers(type));

        for (val player : receivers) {
            if (ignorePlayers.contains(player.getUniqueId())) {
                continue;
            }
            sendMessage(player, type, context);
        }
    }

    public String getServerPlayerCount(@NotNull CorePlayer player, boolean leaving) {
        if (player.getCurrentServer() != null) {
            return getServerPlayerCount(player.getCurrentServer(), leaving, player);
        }
        return "?";
    }

    public String getServerPlayerCount(@Nullable String serverName, boolean leaving, @Nullable CorePlayer player) {
        return getServerPlayerCount(
                Core.getInstance().getPlugin().getServer(serverName),
                leaving,
                player);
    }

    public String getServerPlayerCount(@Nullable CoreBackendServer backendServer,
                                       boolean leaving, @Nullable CorePlayer player) {
        if (backendServer == null) {
            return "?";
        }

        val players = new ArrayList<CorePlayer>();
        val premiumVanish = Core.getInstance().getPlugin().getVanishAPI();

        if (premiumVanish != null && ConfigManager.getPluginConfig()
                .getBoolean("OtherPlugins.PremiumVanish.RemoveVanishedPlayersFromPlayerCount")) {
            val vanishedPlayers = premiumVanish.getInvisiblePlayers();
            // Filter out vanished players
            players.addAll(backendServer.getPlayersConnected().stream()
                    .filter(corePlayer -> !vanishedPlayers.contains(corePlayer.getUniqueId()))
                    .toList());
        }

        int count = players.size();
        if (player != null && leaving) {
            if (players.stream().anyMatch(corePlayer -> corePlayer.getUniqueId().equals(player.getUniqueId()))) {
                count--;
            }
        }

        return String.valueOf(count);
    }

    public String getNetworkPlayerCount(CorePlayer player, Boolean leaving) {
        val players = Core.getInstance()
                .getPlugin()
                .getAllPlayers();
        int count = players.size();

        val premiumVanish = Core.getInstance().getPlugin().getVanishAPI();

        boolean vanished = false;
        if (premiumVanish != null && ConfigManager.getPluginConfig()
                .getBoolean("OtherPlugins.PremiumVanish.RemoveVanishedPlayersFromPlayerCount")) {
            count -= premiumVanish.getInvisiblePlayers().size();
            if (player != null) {
                vanished = premiumVanish.isVanished(player.getUniqueId());
            }
        }

        if (player != null && !vanished && leaving) {
            if (players.stream().map(CorePlayer::getUniqueId).toList()
                    .contains(player.getUniqueId())) {
                count--;
            }
        }
        return count + "";
    }

    public List<TagResolver> handleLpPlaceholders(@NotNull CorePlayer player) {
        if (luckPerms == null) {
            return new ArrayList<>();
        }

        val lpUser = luckPerms.getUserManager().getUser(player.getUniqueId());
        var prefix = "";
        var suffix = "";

        if (lpUser != null) {
            if (lpUser.getCachedData().getMetaData().getPrefix() != null) {
                prefix = lpUser.getCachedData().getMetaData().getPrefix();
            }

            if (lpUser.getCachedData().getMetaData().getSuffix() != null) {
                suffix = lpUser.getCachedData().getMetaData().getSuffix();
            }
        }

        return List.of(
                Placeholder.component("player_prefix", Component.text(prefix)),
                Placeholder.component("player_suffix", Component.text(suffix))
        );
    }

    private List<TagResolver> getTagResolversByMessageKey(MessageType key, MessageContext context) {
        if (!(context instanceof CorePlayer player)) {
            return new ArrayList<>();
        }

        return switch (key) {
            case NETWORK_JOIN -> getNetworkJoinTags(player);
            case NETWORK_FIRST_JOIN -> getNetworkFirstJoinTags(player);
            case NETWORK_SERVER_SWAP -> getNetworkSwapTags(player, context.getServerFrom(), context.getServerTo());
            case NETWORK_QUIT -> getNetworkLeaveTags(player);
            default -> getCommonTags(player);
        };
    }

    private List<TagResolver> getCommonTags(CorePlayer player) {
        val serverName = Optional.ofNullable(player.getCurrentServer())
                .map(CoreBackendServer::getName)
                .map(String::toLowerCase)
                .map(name -> (Component) Component.translatable("server." + name + ".name"))
                .orElseGet(() -> Component.text("???"));
        val tags = new ArrayList<>(handleLpPlaceholders(player));
        tags.addAll(List.of(
                Placeholder.component("player", Component.text(player.getName())),
                Placeholder.component("display_name", Component.text(player.getName())),
                Placeholder.component("server_name", serverName)
        ));
        return tags;
    }

    public List<TagResolver> getNetworkSwapTags(CorePlayer player, String fromName, String toName) {
        val translation = TranslationManager.getInstance().getTranslation(player);
        val toServerPlayerCount = getServerPlayerCount(toName, false, player);
        val fromServerPlayerCount = getServerPlayerCount(fromName, false, player);
        val networkPlayerCount = getNetworkPlayerCount(player, false);
        val toServerName = translation.getServerDisplayName(toName);
        val fromServerName = translation.getServerDisplayName(fromName);
        val tags = new ArrayList<>(getCommonTags(player));
        tags.addAll(List.of(
                Placeholder.component("server_to", Component.text(toServerName)),
                Placeholder.component("server_from", Component.text(fromServerName)),
                Placeholder.component("player_count_server_to", Component.text(toServerPlayerCount)),
                Placeholder.component("player_count_server_from", Component.text(fromServerPlayerCount)),
                Placeholder.component("player_count_network", Component.text(networkPlayerCount))
        ));
        return tags;
    }

    public List<TagResolver> getNetworkFirstJoinTags(CorePlayer player) {
        val serverPlayerCount = getServerPlayerCount(player, false);
        val networkPlayerCount = getNetworkPlayerCount(player, false);
        val tags = new ArrayList<>(getCommonTags(player));
        tags.addAll(List.of(
                Placeholder.component("player_count_server", Component.text(serverPlayerCount)),
                Placeholder.component("player_count_network", Component.text(networkPlayerCount))
        ));
        return tags;
    }

    public List<TagResolver> getNetworkJoinTags(CorePlayer player) {
        val serverPlayerCount = getServerPlayerCount(player, false);
        val networkPlayerCount = getNetworkPlayerCount(player, false);
        val tags = new ArrayList<>(getCommonTags(player));
        tags.addAll(List.of(
                Placeholder.component("player_count_server", Component.text(serverPlayerCount)),
                Placeholder.component("player_count_network", Component.text(networkPlayerCount))
        ));
        return tags;
    }

    public List<TagResolver> getNetworkLeaveTags(CorePlayer player) {
        val serverPlayerCount = getServerPlayerCount(player, true);
        val networkPlayerCount = getNetworkPlayerCount(player, true);
        val tags = new ArrayList<>(getCommonTags(player));
        tags.addAll(List.of(
                Placeholder.component("player_count_server", Component.text(serverPlayerCount)),
                Placeholder.component("player_count_network", Component.text(networkPlayerCount))
        ));
        return tags;
    }

    public void log(String string) {
        Core.getInstance().getPlugin().getCoreLogger().info(string);
    }
}
