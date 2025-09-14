package xyz.earthcow.networkjoinmessages.common.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MessageType {
    // Common
    NO_MORE_ARGUMENTS_NEEDED("no-more-arguments-needed"),
    NO_PERMISSIONS("no-permissions"),
    // Fake Messages
    FAKE_MESSAGE_NO_ARGUMENT("fake-message.no-argument"),
    FAKE_MESSAGE_SWAP_NO_ARGUMENT("fake-message.swap-no-argument"),
    FAKE_MESSAGE_SILENT_NO_PERMISSIONS("fake-message.toggle-silent-no-perm"),
    FAKE_MESSAGE_SILENT_TOGGLE("fake-message.toggle-silent"),
    FAKE_MESSAGE_JOIN_NOTIFICATION("fake-message.join-notification"),
    // Toggle join message
    TOGGLE_JOIN_MISSING_FIRST_ARGUMENT("toggle-join.missing-first-argument"),
    TOGGLE_JOIN_MISSING_STATE("toggle-join.missing-state"),
    TOGGLE_JOIN_CONFIRMATION("toggle-join.confirmation"),
    // System
    CONFIG_RELOADED("config-reloaded"),
    // Broadcasts
    NETWORK_JOIN("network.join"),
    NETWORK_FIRST_JOIN("network.join.first"),
    NETWORK_SERVER_SWAP("network.swap"),
    NETWORK_QUIT("network.leave"),
    // Silent Console Events
    CONSOLE_SILENT_SWAP_EVENT("console-notification.network.swap"),
    CONSOLE_SILENT_JOIN_EVENT("console-notification.network.join"),
    CONSOLE_SILENT_FIRST_JOIN_EVENT("console-notification.network.join.first"),
    CONSOLE_SILENT_QUIT_EVENT("console-notification.network.quit");

    private final String key;

}
