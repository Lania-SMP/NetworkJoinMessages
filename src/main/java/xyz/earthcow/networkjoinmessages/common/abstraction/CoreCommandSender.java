package xyz.earthcow.networkjoinmessages.common.abstraction;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public interface CoreCommandSender {

    String getName();

    void sendMessage(String message);

    void sendMessage(Component component);

    boolean hasPermission(String permission);

    @Nullable
    Locale getEffectiveLocale();

}
