package com.analysis.util;

import com.analysis.dto.DatabaseConnectionDTO;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DatabaseConnectionManager {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionManager.class);
    
    private final Map<String, DataSource> dataSourceCache = new ConcurrentHashMap<>();
    private final Map<String, Connection> hbaseConnectionCache = new ConcurrentHashMap<>();
    
    public Connection getConnection(DatabaseConnectionDTO config) throws SQLException {
        String dbType = config.getDbType().toLowerCase();
        
        switch (dbType) {
            case "mysql":
                return getMySQLConnection(config);
            case "oracle":
                return getOracleConnection(config);
            case "clickhouse":
                return getClickHouseConnection(config);
            case "hbase":
                return getHBaseConnection(config);
            default:
                throw new SQLException("Unsupported database type: " + dbType);
        }
    }
    
    public boolean testConnection(DatabaseConnectionDTO config) {
        try {
            Connection conn = getConnection(config);
            if (conn != null) {
                if ("hbase".equalsIgnoreCase(config.getDbType())) {
                    return true;
                } else {
                    return conn.isValid(5);
                }
            }
            return false;
        } catch (Exception e) {
            logger.error("Connection test failed", e);
            return false;
        }
    }
    
    private Connection getMySQLConnection(DatabaseConnectionDTO config) throws SQLException {
        String cacheKey = String.format("mysql:%s:%s:%s", config.getHost(), config.getPort(), config.getDatabase());
        
        DataSource dataSource = dataSourceCache.computeIfAbsent(cacheKey, k -> {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(String.format("jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC",
                    config.getHost(), config.getPort(), config.getDatabase()));
            hikariConfig.setUsername(config.getUsername());
            hikariConfig.setPassword(config.getPassword());
            hikariConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
            hikariConfig.setMaximumPoolSize(10);
            hikariConfig.setMinimumIdle(2);
            hikariConfig.setConnectionTimeout(30000);
            return new HikariDataSource(hikariConfig);
        });
        
        return dataSource.getConnection();
    }
    
    private Connection getOracleConnection(DatabaseConnectionDTO config) throws SQLException {
        String cacheKey = String.format("oracle:%s:%s:%s", config.getHost(), config.getPort(), config.getDatabase());
        
        DataSource dataSource = dataSourceCache.computeIfAbsent(cacheKey, k -> {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(String.format("jdbc:oracle:thin:@%s:%s:%s",
                    config.getHost(), config.getPort(), config.getDatabase()));
            hikariConfig.setUsername(config.getUsername());
            hikariConfig.setPassword(config.getPassword());
            hikariConfig.setDriverClassName("oracle.jdbc.OracleDriver");
            hikariConfig.setMaximumPoolSize(10);
            hikariConfig.setMinimumIdle(2);
            hikariConfig.setConnectionTimeout(30000);
            return new HikariDataSource(hikariConfig);
        });
        
        return dataSource.getConnection();
    }
    
    private Connection getClickHouseConnection(DatabaseConnectionDTO config) throws SQLException {
        String cacheKey = String.format("clickhouse:%s:%s", config.getHost(), config.getPort());
        
        DataSource dataSource = dataSourceCache.computeIfAbsent(cacheKey, k -> {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(String.format("jdbc:clickhouse://%s:%s/%s",
                    config.getHost(), config.getPort(), config.getDatabase()));
            hikariConfig.setUsername(config.getUsername());
            hikariConfig.setPassword(config.getPassword());
            hikariConfig.setDriverClassName("com.clickhouse.jdbc.ClickHouseDriver");
            hikariConfig.setMaximumPoolSize(10);
            hikariConfig.setMinimumIdle(2);
            hikariConfig.setConnectionTimeout(30000);
            return new HikariDataSource(hikariConfig);
        });
        
        return dataSource.getConnection();
    }
    
    private Connection getHBaseConnection(DatabaseConnectionDTO config) throws SQLException {
        String cacheKey = String.format("hbase:%s:%s", config.getHost(), config.getPort());
        
        try {
            Connection connection = hbaseConnectionCache.get(cacheKey);
            if (connection != null && connection.isValid(5)) {
                return connection;
            }
            
            Configuration hbaseConfig = HBaseConfiguration.create();
            hbaseConfig.set("hbase.zookeeper.quorum", config.getHost());
            hbaseConfig.set("hbase.zookeeper.property.clientPort", config.getPort());
            
            Connection hbaseConn = ConnectionFactory.createConnection(hbaseConfig);
            hbaseConnectionCache.put(cacheKey, hbaseConn);
            
            return hbaseConn;
        } catch (Exception e) {
            throw new SQLException("Failed to connect to HBase: " + e.getMessage(), e);
        }
    }
    
    public void closeConnection(DatabaseConnectionDTO config) {
        String dbType = config.getDbType().toLowerCase();
        
        if (!"hbase".equals(dbType)) {
            String cacheKey = String.format("%s:%s:%s:%s", dbType, config.getHost(), config.getPort(), config.getDatabase());
            DataSource dataSource = dataSourceCache.get(cacheKey);
            if (dataSource instanceof HikariDataSource) {
                ((HikariDataSource) dataSource).close();
                dataSourceCache.remove(cacheKey);
            }
        } else {
            String cacheKey = String.format("hbase:%s:%s", config.getHost(), config.getPort());
            Connection conn = hbaseConnectionCache.get(cacheKey);
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e) {
                    logger.error("Error closing HBase connection", e);
                }
                hbaseConnectionCache.remove(cacheKey);
            }
        }
    }
}
