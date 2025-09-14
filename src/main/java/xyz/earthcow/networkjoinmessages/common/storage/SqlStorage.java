package xyz.earthcow.networkjoinmessages.common.storage;

import java.util.UUID;

public interface SqlStorage extends AutoCloseable {

    boolean initConnectionPool();

    boolean hasPlayerJoined(UUID uniqueId);

    void markPlayerAsJoined(UUID uniqueId, String username);

    boolean importJoinedPlayersFromFile(String path);

}
