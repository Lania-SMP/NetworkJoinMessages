package xyz.earthcow.networkjoinmessages.common.general;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.val;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreBackendServer;
import xyz.earthcow.networkjoinmessages.common.util.MessageType;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
@ToString
@Builder
public class Translation {

    @Builder.Default
    private Map<String, String> serverDisplayNames = new HashMap<>();

    @Builder.Default
    private RandomizedTranslationField serverSwap = RandomizedTranslationField.builder().build();
    @Builder.Default
    private RandomizedTranslationField networkFirstJoin = RandomizedTranslationField.builder().build();
    @Builder.Default
    private RandomizedTranslationField networkJoin = RandomizedTranslationField.builder().build();
    @Builder.Default
    private RandomizedTranslationField networkLeave = RandomizedTranslationField.builder().build();

    @Builder.Default
    private String silentPrefix = "";
    @Builder.Default
    private String noPermissions = "";
    @Builder.Default
    private String noMoreArgumentsNeeded = "";
    @Builder.Default
    private String configReloaded = "";

    public String getMessageByKey(@NotNull MessageType key) {
        return switch (key) {
            case NETWORK_SERVER_SWAP -> serverSwap.getMessage();
            case NETWORK_JOIN -> networkJoin.getMessage();
            case NETWORK_FIRST_JOIN -> networkFirstJoin.getMessage();
            case NETWORK_QUIT -> networkLeave.getMessage();
            default -> "Unknown message key";
        };
    }

    public String getServerDisplayName(@Nullable CoreBackendServer server) {
        val serverKey = Optional.ofNullable(server)
                .map(CoreBackendServer::getName)
                .orElse(null);
        return getServerDisplayName(serverKey);
    }

    public String getServerDisplayName(@Nullable String serverKey) {
        if (serverKey == null) {
            return Optional.ofNullable(serverDisplayNames.get("???")).orElse("???");
        }

        if (!serverDisplayNames.containsKey(serverKey.toLowerCase())) {
            return serverKey;
        }

        return serverDisplayNames.get(serverKey.toLowerCase());
    }

}
