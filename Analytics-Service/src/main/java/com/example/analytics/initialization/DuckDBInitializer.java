package com.example.analytics.initialization;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DuckDBInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public DuckDBInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS payment_transaction_events (
                event_id VARCHAR PRIMARY KEY,
                transaction_id VARCHAR NOT NULL,
                event_type VARCHAR NOT NULL,
                status VARCHAR NOT NULL,
                amount DECIMAL(18, 2),
                currency VARCHAR(3),
                occurred_at TIMESTAMP NOT NULL
            )
            """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS wallet_events (
                event_id VARCHAR PRIMARY KEY,
                transaction_id VARCHAR NOT NULL,
                wallet_id VARCHAR NOT NULL,
                event_type VARCHAR NOT NULL,
                amount DECIMAL(18, 2) NOT NULL,
                currency VARCHAR(3),
                created_at TIMESTAMP NOT NULL
            )
            """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS payment_processing_events (
                event_id VARCHAR PRIMARY KEY,
                transaction_id VARCHAR NOT NULL,
                service_name VARCHAR NOT NULL,
                status VARCHAR NOT NULL,
                error_code VARCHAR,
                error_message VARCHAR,
                processing_duration_ms BIGINT,
                created_at TIMESTAMP NOT NULL
            )
            """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS analytics_schema_version (
                version INTEGER PRIMARY KEY,
                description VARCHAR NOT NULL,
                installed_at TIMESTAMP NOT NULL
            )
            """);

        jdbcTemplate.update("""
            INSERT INTO analytics_schema_version (version, description, installed_at)
            SELECT 1, 'Initial payment analytics schema', CURRENT_TIMESTAMP
            WHERE NOT EXISTS (
                SELECT 1 FROM analytics_schema_version WHERE version = 1
            )
            """);

        try {
            jdbcTemplate.execute("INSTALL httpfs");
            jdbcTemplate.execute("LOAD httpfs");

            jdbcTemplate.execute("""
                CREATE OR REPLACE SECRET localstack_s3 (
                    TYPE S3,
                    PROVIDER config,
                    KEY_ID 'test',
                    SECRET 'test',
                    REGION 'us-east-1',
                    ENDPOINT 'localstack:4566',
                    URL_STYLE 'path',
                    USE_SSL false
                )
            """);
        } catch (Exception e) {
            System.err.println("Warning: Could not initialize DuckDB S3 extensions: " + e.getMessage());
        }
    }
}
