package com.black.blackincmegastore.integration.tomee;

import com.zaxxer.hikari.HikariDataSource;
import org.apache.openejb.resource.jdbc.pool.PoolDataSourceCreator;

import javax.sql.CommonDataSource;
import javax.sql.DataSource;
import java.util.Properties;

public class HikariDataSourceCreator extends PoolDataSourceCreator {

    @Override
    public DataSource pool(String name, DataSource dataSource, Properties properties) {
        HikariDataSource pool = build(HikariDataSource.class, properties);
        pool.setPoolName(name);
        pool.setDataSource(dataSource);
        return pool;
    }

    @Override
    public CommonDataSource pool(String name, String driver, Properties properties) {
        DatabaseInitializer.ensureDatabaseExists();
        HikariDataSource pool = build(HikariDataSource.class, properties);
        pool.setPoolName(name);
        pool.setDriverClassName(driver);
        pool.setJdbcUrl(EnvConfig.get("STORE_DB_URL"));
        pool.setUsername(EnvConfig.get("STORE_DB_USER"));
        pool.setPassword(EnvConfig.get("STORE_DB_PASSWORD"));
        return pool;
    }

    @Override
    protected void doDestroy(CommonDataSource dataSource) {
        if (dataSource instanceof HikariDataSource hikariDataSource) {
            hikariDataSource.close();
        }
    }
}
