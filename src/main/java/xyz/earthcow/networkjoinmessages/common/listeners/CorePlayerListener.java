package xyz.earthcow.networkjoinmessages.common.listeners;

import lombok.val;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreBackendServer;
import xyz.earthcow.networkjoinmessages.common.abstraction.CorePlayer;
import xyz.earthcow.networkjoinmessages.common.abstraction.CorePlugin;
import xyz.earthcow.networkjoinmessages.common.abstraction.PremiumVanish;
import xyz.earthcow.networkjoinmessages.common.abstraction.ServerType;
import xyz.earthcow.networkjoinmessages.common.config.ConfigManager;
import xyz.earthcow.networkjoinmessages.common.events.NetworkJoinEvent;
import xyz.earthcow.networkjoinmessages.common.events.NetworkQuitEvent;
import xyz.earthcow.networkjoinmessages.common.events.SwapServerEvent;
import xyz.earthcow.networkjoinmessages.common.general.Core;
import xyz.earthcow.networkjoinmessages.common.general.Storage;
import xyz.earthcow.networkjoinmessages.common.util.MessageContext;
import xyz.earthcow.networkjoinmessages.common.util.MessageHandler;
import xyz.earthcow.networkjoinmessages.common.util.MessageType;

import java.util.Optional;

public class CorePlayerListener {

    private final Core core = Core.getInstance();
    private final CorePlugin plugin = core.getPlugin();

    @Nullable
    private final PremiumVanish premiumVanish = plugin.getVanishAPI();

    private void handlePlayerJoin(@NotNull CorePlayer player, @NotNull CoreBackendServer server) {
        Storage.getInstance().setConnected(player, true);
        player.setLastKnownConnectedServer(server);

        boolean firstJoin = !core.getStorage().hasPlayerJoined(player.getUniqueId());

        if (!firstJoin && !Storage.getInstance().isJoinNetworkMessageEnabled()) {
            return;
        }

        if (firstJoin) {
            core.getStorage().markPlayerAsJoined(player.getUniqueId(), player.getName());
            if (!Storage.getInstance().isFirstJoinNetworkMessageEnabled()) {
                return;
            }
        }

        // Blacklist Check
        if (Storage.getInstance().blacklistCheck(player)) {
            return;
        }

        if (Storage.getInstance().shouldSuppressLimboJoin() && player.isInLimbo()) {
            return;
        }

        val isSilent = Storage.getInstance().getAdminMessageState(player);
        val messageType = firstJoin ? MessageType.NETWORK_FIRST_JOIN : MessageType.NETWORK_JOIN;
        val context = new MessageContext(player, "", "", isSilent);

        if (isSilent) {
            if (player.hasPermission("networkjoinmessages.fakemessage")) {
                MessageHandler.getInstance().sendMessage(player, MessageType.FAKE_MESSAGE_JOIN_NOTIFICATION, context);
            }

            core.silentEvent(messageType, context);

            // Send to admin players
            if (Storage.getInstance().notifyAdminsOnSilentMove()) {
                val permittedPlayers = plugin.getAllPlayers().stream()
                        .filter(networkPlayer -> networkPlayer.hasPermission("networkjoinmessages.silent"))
                        .toList();

                for (val receiver : permittedPlayers) {
                    MessageHandler.getInstance().sendMessage(receiver, messageType, context);
                }
            }
        } else {
            // Not silent
            MessageHandler.getInstance().broadcastMessage(messageType, context);
        }

        // All checks have passed to reach this point
        // Call the custom NetworkJoinEvent
        val networkJoinEvent = new NetworkJoinEvent(player, server.getName(), isSilent, firstJoin);
        core.getDiscordWebhookIntegration().onNetworkJoin(networkJoinEvent);
        plugin.fireEvent(networkJoinEvent);
    }

    private void handlePlayerSwap(@NotNull CorePlayer player, @NotNull CoreBackendServer server, boolean fromLimbo) {
        player.setLastKnownConnectedServer(server);

        if (Storage.getInstance().shouldSuppressLimboSwap() && fromLimbo) {
            return;
        }

        if (!Storage.getInstance().isElsewhere(player)) {
            return;
        }

        val to = server.getName();
        val from = Storage.getInstance().getFrom(player);

        if (!Storage.getInstance().isSwapServerMessageEnabled()) {
            return;
        }

        if (Storage.getInstance().blacklistCheck(from, to)) {
            return;
        }

        val isSilent = Storage.getInstance().getAdminMessageState(player);
        val context = new MessageContext(player, from, to, isSilent);

        // Silent
        if (isSilent) {
            Core.getInstance().silentEvent(MessageType.NETWORK_SERVER_SWAP, context);
            if (Storage.getInstance().notifyAdminsOnSilentMove()) {
                for (val receiver : plugin.getAllPlayers()) {
                    if (receiver.hasPermission("networkjoinmessages.silent")) {
                        MessageHandler.getInstance().sendMessage(receiver, MessageType.NETWORK_SERVER_SWAP, context);
                    }
                }
            }
        } else {
            MessageHandler.getInstance().broadcastMessage(MessageType.NETWORK_SERVER_SWAP, context);
        }

        // Call the custom ServerSwapEvent
        val swapServerEvent = new SwapServerEvent(player, from, to, isSilent);
        core.getDiscordWebhookIntegration().onSwapServer(swapServerEvent);
        plugin.fireEvent(swapServerEvent);
    }

    public void onPreConnect(CorePlayer player, String previousServerName) {
        if (player == null) {
            return;
        }

        if (previousServerName != null) {
            Storage.getInstance().setFrom(player, previousServerName);
        }
    }

    public void onServerConnected(@NotNull CorePlayer player, @NotNull CoreBackendServer server, @Nullable CoreBackendServer previousServer) {
        plugin.runTaskAsync(() -> {
            // PremiumVanish
            if (premiumVanish != null) {
                if (ConfigManager.getPluginConfig().getBoolean("Settings.OtherPlugins.PremiumVanish.ToggleFakemessageWhenVanishing")) {
                    Storage.getInstance().setAdminMessageState(player, premiumVanish.isVanished(player.getUniqueId()));
                }
            }

            if (!Storage.getInstance().isConnected(player)) {
                // If the player is NOT already connected they have just joined the network
                handlePlayerJoin(player, server);
                return;
            }
            // If the player IS already connected, then they have just switched servers

            // If the server type is Velocity and the previous server is null then the player MUST have come from a LimboAPI server
            boolean fromLimbo = plugin.getServerType().equals(ServerType.VELOCITY) && previousServer == null;
            handlePlayerSwap(player, server, fromLimbo);
        });
    }

    public void onDisconnect(CorePlayer player) {
        if (player == null) {
            return;
        }

        if (!Storage.getInstance().isConnected(player)) {
            plugin.getPlayerManager().removePlayer(player.getUniqueId());
            return;
        }

        Storage.getInstance().setConnected(player, false);

        if (!Storage.getInstance().isLeaveNetworkMessageEnabled()) {
            plugin.getPlayerManager().removePlayer(player.getUniqueId());
            return;
        }

        if (Storage.getInstance().blacklistCheck(player)) {
            plugin.getPlayerManager().removePlayer(player.getUniqueId());
            return;
        }

        if (Storage.getInstance().shouldSuppressLimboLeave() && player.isInLimbo()) {
            plugin.getPlayerManager().removePlayer(player.getUniqueId());
            return;
        }

        // PremiumVanish
        if (premiumVanish != null) {
            if (ConfigManager.getPluginConfig().getBoolean("Settings.OtherPlugins.PremiumVanish.ToggleFakemessageWhenVanishing")) {
                Storage.getInstance().setAdminMessageState(player, premiumVanish.isVanished(player.getUniqueId()));
            }
        }

        val from = Optional.ofNullable(player.getCurrentServer()).map(CoreBackendServer::getName).orElse("");
        val isSilent = Storage.getInstance().getAdminMessageState(player);
        val context = new MessageContext(player, from, "", isSilent);

        // Silent
        if (isSilent) {
            core.silentEvent(MessageType.NETWORK_QUIT, context);
            if (Storage.getInstance().notifyAdminsOnSilentMove()) {
                for (val receiver : plugin.getAllPlayers()) {
                    if (receiver.hasPermission("networkjoinmessages.silent")) {
                        MessageHandler.getInstance().sendMessage(receiver, MessageType.NETWORK_QUIT, context);
                    }
                }
            }
        } else {
            MessageHandler.getInstance().broadcastMessage(MessageType.NETWORK_QUIT, context);
        }

        // Call the custom NetworkQuitEvent
        val networkQuitEvent = new NetworkQuitEvent(player, from, isSilent);
        core.getDiscordWebhookIntegration().onNetworkQuit(networkQuitEvent);
        plugin.fireEvent(networkQuitEvent);

        plugin.getPlayerManager().removePlayer(player.getUniqueId());
    }
}
