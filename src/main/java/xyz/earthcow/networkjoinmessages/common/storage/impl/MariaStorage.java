package xyz.earthcow.networkjoinmessages.common.storage.impl;

public class MariaStorage extends AbstractSqlStorage {

    @Override
    protected String getDriverClassName() {
        return "org.mariadb.jdbc.Driver";
    }

    @Override
    protected String getJdbcUrlFormat() {
        return "jdbc:mariadb://%host%:%port%/%database%%params%";
    }

    @Override
    protected String getCreateTableSqlFormat() {
        return """
                CREATE TABLE IF NOT EXISTS %s (
                    player_uuid uuid NOT NULL,
                    player_name tinytext NOT NULL,
                    PRIMARY KEY(player_uuid)
                )
                """;
    }

    @Override
    protected String getHasPlayerJoinedSqlFormat() {
        return "SELECT 1 FROM %s WHERE player_uuid = ?";
    }

    @Override
    protected String getMarkPlayerAsJoinedSqlFormat() {
        return """
                INSERT INTO %s (player_uuid, player_name)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE
                    player_name = VALUES(player_name);
                """;
    }
}
