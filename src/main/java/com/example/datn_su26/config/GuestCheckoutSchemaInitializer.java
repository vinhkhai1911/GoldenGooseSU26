package com.example.datn_su26.config;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class GuestCheckoutSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(GuestCheckoutSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public GuestCheckoutSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureSchema();
    }

    public void ensureSchema() {
        if (!isSqlServer()) {
            return;
        }

        addColumnIfMissing("gio_hang", "client_key", "NVARCHAR(64) NULL");
        addColumnIfMissing("hoa_don", "ten_khach_le", "NVARCHAR(150) NULL");
        addColumnIfMissing("hoa_don", "email_khach_le", "NVARCHAR(150) NULL");
        addColumnIfMissing("hoa_don", "sdt_khach_le", "NVARCHAR(20) NULL");
        addColumnIfMissing("hoa_don", "client_key_khach_le", "NVARCHAR(64) NULL");
    }

    private void addColumnIfMissing(String tableName, String columnName, String columnDefinition) {
        try {
            jdbcTemplate.execute("""
                    IF COL_LENGTH('%s', '%s') IS NULL
                    BEGIN
                        ALTER TABLE %s ADD %s %s;
                    END
                    """.formatted(tableName, columnName, tableName, columnName, columnDefinition));
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them cot {} vao bang {}.", columnName, tableName, exception);
        }
    }

    private boolean isSqlServer() {
        try (Connection connection = dataSource.getConnection()) {
            String productName = connection.getMetaData().getDatabaseProductName();
            return productName != null && productName.toLowerCase().contains("sql server");
        } catch (SQLException exception) {
            LOGGER.warn("Khong the xac dinh loai database.", exception);
            return false;
        }
    }
}
