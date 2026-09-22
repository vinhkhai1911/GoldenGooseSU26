package com.example.datn_su26.config;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class InventoryHistorySchemaInitializer implements ApplicationRunner {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public InventoryHistorySchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isSqlServer()) {
            return;
        }
        jdbcTemplate.execute("""
                IF OBJECT_ID('lich_su_kho', 'U') IS NULL
                BEGIN
                    CREATE TABLE lich_su_kho (
                        id_lich_su_kho INT IDENTITY PRIMARY KEY,
                        id_spct INT NOT NULL,
                        loai NVARCHAR(50) NOT NULL,
                        so_luong INT NOT NULL,
                        nguoi_thuc_hien NVARCHAR(150) NOT NULL,
                        ngay_tao DATETIME NOT NULL DEFAULT GETDATE(),
                        CONSTRAINT fk_lich_su_kho_spct FOREIGN KEY (id_spct)
                            REFERENCES san_pham_chi_tiet(id_spct)
                    );
                END
                """);
    }

    private boolean isSqlServer() {
        try (Connection connection = dataSource.getConnection()) {
            String productName = connection.getMetaData().getDatabaseProductName();
            return productName != null && productName.toLowerCase().contains("sql server");
        } catch (SQLException exception) {
            return false;
        }
    }
}
