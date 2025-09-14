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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CoreFakeCommand implements Command {

    private final List<String> COMMAND_ARGS = ImmutableList.of(
            "fakejoin", "fakequit", "fakeswitch", "fj", "fq", "fs", "toggle"
    );

    @Override
    public void execute(CoreCommandSender coreCommandSender, String[] args) {
        if (!(coreCommandSender instanceof CorePlayer player)) {
            coreCommandSender.sendMessage("Only players can run this command!");
            return;
        }

        val serverFrom = Optional.ofNullable(player.getCurrentServer()).map(CoreBackendServer::getName).orElse("");
        val context = new MessageContext(player, serverFrom, "", false);

        if (!player.hasPermission("networkjoinmessages.fakemessage")) {
            MessageHandler.getInstance().sendMessage(player, MessageType.NO_PERMISSIONS, context);
            return;
        }

        if (args.length < 1) {
            MessageHandler.getInstance().sendMessage(player, MessageType.FAKE_MESSAGE_NO_ARGUMENT, context);
            return;
        }

        String message;

        switch (args[0].toLowerCase()) {
            case "fakejoin":
            case "fj":
                MessageHandler.getInstance().broadcastMessage(MessageType.NETWORK_JOIN, context);
                return;
            case "fakequit":
            case "fq":
                MessageHandler.getInstance().broadcastMessage(MessageType.NETWORK_QUIT, context);
                return;
            case "fakeswitch":
            case "fs":
                if (args.length < 3) {
                    MessageHandler.getInstance().sendMessage(player, MessageType.FAKE_MESSAGE_SWAP_NO_ARGUMENT, context);
                    return;
                }

                val fromName = args[1];
                val toName = args[2];
                val swapContext = new MessageContext(player, fromName, toName, false);
                MessageHandler.getInstance().broadcastMessage(MessageType.NETWORK_SERVER_SWAP, swapContext);
                return;
            case "toggle":
                if (!player.hasPermission("networkjoinmessages.silent")) {
                    MessageHandler.getInstance().sendMessage(player, MessageType.FAKE_MESSAGE_SILENT_NO_PERMISSIONS, context);
                    return;
                }

                val isSilent = !Storage.getInstance().getAdminMessageState(player);
                val toggleContext = new MessageContext()
                        .setTarget(player)
                        .setServerFrom(context.getServerFrom())
                        .setServerTo(context.getServerTo())
                        .setSilent(context.isSilent())
                        .setAdditional(Map.of("state", String.valueOf(isSilent)));
                Storage.getInstance().setAdminMessageState(player, isSilent);
                MessageHandler.getInstance().sendMessage(player, MessageType.FAKE_MESSAGE_SILENT_TOGGLE, toggleContext);
        }
    }

    @Override
    public String getRequiredPermission() {
        return "networkjoinmessages.fakemessage";
    }

    private List<String> getServerNameTabCompletion(CoreCommandSender commandSender) {
        val locale = commandSender.getEffectiveLocale();
        val names = TranslationManager.getInstance().getTranslation(locale).getServerDisplayNames().keySet();
        return new ArrayList<>(names);
    }

    @Override
    public List<String> getTabCompletion(CoreCommandSender cmdSender, String[] args) {
        switch (args.length) {
            case 0:
            case 1:
                return COMMAND_ARGS;
            case 2:
            case 3:
                if (args[0].equalsIgnoreCase("fs") || args[0].equalsIgnoreCase("fakeswitch")) {
                    return getServerNameTabCompletion(cmdSender);
                } else {
                    return ImmutableList.of(
                            TranslationManager.getInstance().getTranslation(cmdSender).getNoMoreArgumentsNeeded()
                    );
                }
            default:
                return ImmutableList.of(
                        TranslationManager.getInstance().getTranslation(cmdSender).getNoMoreArgumentsNeeded()
                );
        }
    }
}