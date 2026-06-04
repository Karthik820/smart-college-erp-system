package com.smartcollege.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Statement;

@Component
@Order(1) // Run database health check before seeder
public class DatabaseHealthChecker implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthChecker.class);
    private final DataSource dataSource;

    public DatabaseHealthChecker(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("====================================================================");
        logger.info("STARTING DATABASE CONNECTION HEALTH CHECK...");
        logger.info("====================================================================");
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            logger.info("DATABASE HEALTH CHECK: SUCCESS");
            logger.info("Connected to: {}", metaData.getDatabaseProductName());
            logger.info("Version: {}", metaData.getDatabaseProductVersion());
            logger.info("JDBC Driver: {}", metaData.getDriverName());

            try (Statement statement = connection.createStatement()) {
                statement.execute("SELECT 1");
                logger.info("Test query (SELECT 1) executed successfully.");
            }
            logger.info("====================================================================");
        } catch (Exception e) {
            logger.error("====================================================================");
            logger.error("DATABASE HEALTH CHECK: FAILED!");
            logger.error("Unable to establish connection to the configured datasource.", e);
            logger.error("Please verify your SPRING_DATASOURCE_URL/DB_URL or credentials.");
            logger.error("====================================================================");
            throw new RuntimeException("Application startup terminated: Database health check failed.", e);
        }
    }
}
