package org.guio.app;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class Database {
    private static HikariDataSource dataSource;
    
    private Database() {}
    
    public static synchronized DataSource getDataSource(RDatabaseConfig config) {
        if (dataSource == null) {
            var hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(config.jdbcUrl());
            hikariConfig.setUsername(config.user());
            hikariConfig.setPassword(config.password());
            
            dataSource = new HikariDataSource(hikariConfig);
        }
        return dataSource;
    }
    
    public static synchronized void closeDataSource() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
