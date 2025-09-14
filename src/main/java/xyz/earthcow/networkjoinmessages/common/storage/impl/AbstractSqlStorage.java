package xyz.earthcow.networkjoinmessages.common.storage.impl;

import com.google.gson.JsonParser;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.val;
import xyz.earthcow.networkjoinmessages.common.config.ConfigManager;
import xyz.earthcow.networkjoinmessages.common.general.Core;
import xyz.earthcow.networkjoinmessages.common.storage.SqlStorage;
import xyz.earthcow.networkjoinmessages.common.util.DriverShim;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public abstract class AbstractSqlStorage implements SqlStorage {

    protected HikariDataSource dataSource;

    protected abstract String getDriverClassName();

    protected abstract String getJdbcUrlFormat();

    @Override
    public boolean initConnectionPool() {
        registerDriver();
        if (!createConnectionPool()) {
            return false;
        }

        try (val conn = dataSource.getConnection()) {
            if (conn.isValid(1)) {
                Core.getInstance().getPlugin().getCoreLogger()
                        .info("Successfully connected to the database");
            } else {
                Core.getInstance().getPlugin().getCoreLogger()
                        .severe("Failed to connect to the database");
                return false;
            }
        } catch (SQLException sqe) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .error("Failed to connect to the database", sqe);
            return false;
        }
        return true;
    }

    private String constructJdbcUrl() {
        val cfg = ConfigManager.getStorageProperties();
        return getJdbcUrlFormat()
                .replace("%host%", cfg.host())
                .replace("%port%", String.valueOf(cfg.port()))
                .replace("%database%", cfg.database())
                .replace("%file%", cfg.fileName())
                .replace("%params%", cfg.params());
    }

    private boolean createConnectionPool() {
        val cfg = ConfigManager.getStorageProperties();
        val config = new HikariConfig();
        val url = constructJdbcUrl();
        config.setJdbcUrl(url);
        config.setUsername(cfg.user());
        config.setPassword(cfg.password());
        config.setDriverClassName(getDriverClassName());
        config.setMaximumPoolSize(cfg.maxPoolSize());
        config.setMinimumIdle(cfg.minIdle());
        config.setConnectionTimeout(cfg.connectionTimeout());
        config.setIdleTimeout(cfg.idleTimeout());
        config.setMaxLifetime(cfg.maxLifetime());
        config.setConnectionTestQuery("SELECT 1");
        try {
            dataSource = new HikariDataSource(config);

            if (cfg.isCreateTables()) {
                createDatabaseTable();
            }
            return true;
        } catch (SQLException sqe) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .error("Error while connecting to the database", sqe);
            return false;
        }
    }

    @Override
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    protected void registerDriver() {
        val driverClassName = getDriverClassName();
        boolean alreadyRegistered = false;

        val drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            if (drivers.nextElement().getClass().getName().equals(driverClassName)) {
                alreadyRegistered = true;
                break;
            }
        }

        if (!alreadyRegistered) {
            try {
                val clazz = Class.forName(driverClassName, true, getClass().getClassLoader());
                val realDriver = (Driver) clazz.getDeclaredConstructor().newInstance();
                DriverManager.registerDriver(new DriverShim(realDriver));
            } catch (Exception e) {
                Core.getInstance().getPlugin().getCoreLogger()
                        .error("Failed to manually register JDBC driver: " + driverClassName, e);
            }
        }
    }

    protected String enrichQuery(String src) {
        return String.format(src, ConfigManager.getStorageProperties().tableName());
    }

    protected abstract String getCreateTableSqlFormat();

    protected void createDatabaseTable() throws SQLException {
        Core.getInstance().getPlugin().getCoreLogger().debug("Creating database table");

        val query = enrichQuery(getCreateTableSqlFormat());
        try (val conn = dataSource.getConnection(); val st = conn.prepareStatement(query)) {
            st.executeUpdate();
        }
    }

    protected abstract String getHasPlayerJoinedSqlFormat();

    @Override
    public synchronized boolean hasPlayerJoined(UUID uniqueId) {
        val query = enrichQuery(getHasPlayerJoinedSqlFormat());
        try (val conn = dataSource.getConnection(); val st = conn.prepareStatement(query)) {
            st.setString(1, uniqueId.toString());
            try (ResultSet rs = st.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .error("SQL Failure: Failed to determine if " + uniqueId + " has joined before", e);
            return false;
        }
    }

    protected abstract String getMarkPlayerAsJoinedSqlFormat();

    @Override
    public synchronized void markPlayerAsJoined(UUID uniqueId, String username) {
        val query = enrichQuery(getMarkPlayerAsJoinedSqlFormat());
        try (val conn = dataSource.getConnection(); val st = conn.prepareStatement(query)) {
            st.setString(1, uniqueId.toString());
            st.setString(2, username);
            st.executeUpdate();
        } catch (SQLException e) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .error("SQL Failure: Failed to mark player joined for player " + username, e);
        }
    }

    @Override
    public boolean importJoinedPlayersFromFile(String userCacheStr) {
        val userCachePath = Paths.get(userCacheStr);
        if (!Files.exists(userCachePath)) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .warn("Failed to import joined players from cache file: File not found");
            return false;
        }

        try {
            val json = new String(Files.readAllBytes(userCachePath));
            val entries = JsonParser.parseString(json).getAsJsonArray();

            for (val entry : entries) {
                val obj = entry.getAsJsonObject();
                val username = obj.get("name").getAsString();
                val uuid = UUID.fromString(obj.get("uuid").getAsString());

                markPlayerAsJoined(uuid, username);
            }
        } catch (Exception e) {
            Core.getInstance().getPlugin().getCoreLogger()
                    .error("Failed to import joined players from cache file", e);
            return false;
        }
        return true;
    }

}
