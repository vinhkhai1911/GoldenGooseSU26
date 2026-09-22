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
public class CustomerPhoneSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerPhoneSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public CustomerPhoneSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isSqlServer()) {
            return;
        }
        try {
            jdbcTemplate.execute("""
                    IF COL_LENGTH('nguoi_dung', 'so_dien_thoai') IS NULL
                    BEGIN
                        ALTER TABLE nguoi_dung ADD so_dien_thoai NVARCHAR(20) NULL;
                    END
                    """);
            jdbcTemplate.execute("""
                    IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ux_nguoi_dung_so_dien_thoai')
                    BEGIN
                        CREATE UNIQUE INDEX ux_nguoi_dung_so_dien_thoai
                        ON nguoi_dung(so_dien_thoai)
                        WHERE so_dien_thoai IS NOT NULL;
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the cap nhat cot so_dien_thoai cho nguoi_dung.", exception);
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
