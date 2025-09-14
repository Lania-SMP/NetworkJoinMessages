package xyz.earthcow.networkjoinmessages.common.commands;

import com.google.common.collect.ImmutableList;
import lombok.val;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreBackendServer;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreCommandSender;
import xyz.earthcow.networkjoinmessages.common.abstraction.CorePlayer;
import xyz.earthcow.networkjoinmessages.common.general.Storage;
import xyz.earthcow.networkjoinmessages.common.general.TranslationManager;
import xyz.earthcow.networkjoinmessages.common.util.MessageContext;
import xyz.earthcow.networkjoinmessages.common.util.MessageHandler;
import xyz.earthcow.networkjoinmessages.common.util.MessageType;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CoreToggleJoinCommand implements Command {

    private final List<String> COMMAND_ARGS = ImmutableList.of(
            "join", "leave", "quit", "switch", "all"
    );

    @Override
    public void execute(CoreCommandSender coreCommandSender, String[] args) {
        if (!(coreCommandSender instanceof CorePlayer player)) {
            coreCommandSender.sendMessage("Only players can run this command!");
            return;
        }

        val context = new MessageContext()
                .setTarget(player)
                .setServerFrom(Optional.ofNullable(player.getCurrentServer()).map(CoreBackendServer::getName).orElse(""));

        if (!player.hasPermission("networkjoinmessages.togglemessage")) {
            MessageHandler.getInstance().sendMessage(player, MessageType.NO_PERMISSIONS, context);
            return;
        }

        if (args.length < 1) {
            MessageHandler.getInstance().sendMessage(player, MessageType.TOGGLE_JOIN_MISSING_FIRST_ARGUMENT, context);
            return;
        }

        if (args.length < 2) {
            MessageHandler.getInstance().sendMessage(player, MessageType.TOGGLE_JOIN_MISSING_STATE, context);
            return;
        }

        val mode = args[0].toLowerCase();
        val state = args[1].equalsIgnoreCase("on") || args[1].equalsIgnoreCase("true");

        if (!COMMAND_ARGS.contains(mode)) {
            MessageHandler.getInstance().sendMessage(player, MessageType.TOGGLE_JOIN_MISSING_FIRST_ARGUMENT, context);
            return;
        }

        context.setAdditional(Map.of("mode", mode, "state", String.valueOf(state)));
        Storage.getInstance().setSendMessageState(mode, player.getUniqueId(), state);
        MessageHandler.getInstance().sendMessage(player, MessageType.TOGGLE_JOIN_CONFIRMATION, context);
    }

    @Override
    public String getRequiredPermission() {
        return "networkjoinmessages.togglemessage";
    }

    @Override
    public List<String> getTabCompletion(CoreCommandSender coreCommandSender, String[] args) {
        return switch (args.length) {
            case 0, 1 -> COMMAND_ARGS;
            case 2 -> ImmutableList.of("on", "off");
            default -> ImmutableList.of(
                    TranslationManager.getInstance().getTranslation(coreCommandSender).getNoMoreArgumentsNeeded()
            );
        };
    }
}