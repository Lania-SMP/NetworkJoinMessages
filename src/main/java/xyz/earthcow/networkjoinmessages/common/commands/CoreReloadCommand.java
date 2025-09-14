package xyz.earthcow.networkjoinmessages.common.commands;

import xyz.earthcow.networkjoinmessages.common.abstraction.CoreCommandSender;
import xyz.earthcow.networkjoinmessages.common.general.Core;
import xyz.earthcow.networkjoinmessages.common.util.MessageContext;
import xyz.earthcow.networkjoinmessages.common.util.MessageHandler;
import xyz.earthcow.networkjoinmessages.common.util.MessageType;

import java.util.List;

public class CoreReloadCommand implements Command {

    @Override
    public void execute(CoreCommandSender coreCommandSender, String[] args) {
        if (coreCommandSender.hasPermission("networkjoinmessages.reload")) {
            Core.getInstance().loadConfig();
            MessageHandler.getInstance().sendMessage(coreCommandSender,
                    MessageType.CONFIG_RELOADED,
                    new MessageContext().setTarget(coreCommandSender)
            );
        }
    }

    @Override
    public String getRequiredPermission() {
        return "networkjoinmessages.reload";
    }

    @Override
    public List<String> getTabCompletion(CoreCommandSender coreCommandSender, String[] args) {
        return null;
    }
}