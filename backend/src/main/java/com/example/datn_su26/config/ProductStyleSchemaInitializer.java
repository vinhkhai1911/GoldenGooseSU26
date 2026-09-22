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
public class ProductStyleSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductStyleSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public ProductStyleSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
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
                    IF COL_LENGTH('san_pham', 'id_kieu_dang') IS NULL
                    BEGIN
                        ALTER TABLE san_pham ADD id_kieu_dang INT NULL;
                    END
                    """);
            jdbcTemplate.execute("""
                    UPDATE san_pham
                    SET id_kieu_dang = (
                        SELECT MIN(spct.id_kieu_dang)
                        FROM san_pham_chi_tiet spct
                        WHERE spct.id_san_pham = san_pham.id_san_pham
                    )
                    WHERE id_kieu_dang IS NULL;
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the chuyen kieu dang sang san pham.", exception);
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
