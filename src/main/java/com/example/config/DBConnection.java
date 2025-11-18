package com.example.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;

public final class DBConnection {
    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);
    private static final HikariDataSource ds;

    static {
        HikariConfig cfg = new HikariConfig();
        try {
            cfg.setJdbcUrl("jdbc:mysql://localhost:3306/social_media_app02?useSSL=false&serverTimezone=UTC");
            cfg.setUsername("root");
            cfg.setPassword("root");
            cfg.setMaximumPoolSize(10);
            cfg.setMinimumIdle(2);
            cfg.addDataSourceProperty("cachePrepStmts", "true");
            cfg.addDataSourceProperty("prepStmtCacheSize", "250");
            cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

            logger.debug("Database Config -> URL: {}, User: {}", cfg.getJdbcUrl(), cfg.getUsername());

            ds = new HikariDataSource(cfg);
            logger.info("HikariCP Connection Pool initialized successfully.");
        } catch (Exception e) {
            logger.error("Failed to initialize HikariCP Connection Pool.", e);
            throw new RuntimeException("Error initializing database connection pool.", e);
        }
    }

    private DBConnection() {

    }

    public static DataSource getDataSource() {
        return ds;
    }

    public static void closePool() {
        if (ds != null && !ds.isClosed()) {
            ds.close();
            logger.info("HikariCP Connection Pool closed successfully.");
        }
    }
}