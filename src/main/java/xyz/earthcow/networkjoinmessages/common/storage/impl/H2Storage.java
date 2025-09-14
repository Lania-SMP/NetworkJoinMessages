package xyz.earthcow.networkjoinmessages.common.storage.impl;

public class H2Storage extends AbstractSqlStorage {

    @Override
    protected String getDriverClassName() {
        return "org.h2.Driver";
    }

    @Override
    protected String getJdbcUrlFormat() {
        return "jdbc:h2:file:%file%";
    }

    @Override
    protected String getCreateTableSqlFormat() {
        return """
                  CREATE TABLE IF NOT EXISTS %s (
                      player_uuid VARCHAR(36) PRIMARY KEY,
                      player_name VARCHAR(64) NOT NULL
                  )
                """;
    }

    @Override
    protected String getHasPlayerJoinedSqlFormat() {
        return "SELECT 1 FROM %s WHERE player_uuid = ?";
    }

    @Override
    protected String getMarkPlayerAsJoinedSqlFormat() {
        return "MERGE INTO players_joined (player_uuid, player_name) KEY(player_uuid) VALUES (?, ?)";
    }

}
