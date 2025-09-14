package xyz.earthcow.networkjoinmessages.common.config;

public record StorageProperties(
        StorageType type,
        String host,
        int port,
        String database,
        String user,
        String password,
        String params,
        String tableName,
        boolean isCreateTables,

        // For H2 file
        String fileName,

        // HikariCP fields
        int maxPoolSize,
        int minIdle,
        long connectionTimeout,
        long idleTimeout,
        long maxLifetime,
        int prepStmtCacheSize,
        int prepStmtCacheSqlLimit
) {
}
