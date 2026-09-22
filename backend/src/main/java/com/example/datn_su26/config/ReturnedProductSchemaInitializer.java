package com.example.datn_su26.config;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ReturnedProductSchemaInitializer implements ApplicationRunner {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public ReturnedProductSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isSqlServer()) {
            return;
        }
        jdbcTemplate.execute("""
                IF OBJECT_ID('san_pham_hoan_tra', 'U') IS NULL
                BEGIN
                    CREATE TABLE san_pham_hoan_tra (
                        id_san_pham_hoan_tra INT IDENTITY PRIMARY KEY,
                        id_chi_tiet_tra_hang INT NOT NULL,
                        id_spct INT NOT NULL,
                        so_luong INT NOT NULL,
                        ly_do NVARCHAR(1000) NULL,
                        ngay_tao DATETIME NOT NULL DEFAULT GETDATE(),
                        CONSTRAINT fk_spht_chi_tiet_tra_hang FOREIGN KEY (id_chi_tiet_tra_hang)
                            REFERENCES chi_tiet_tra_hang(id_chi_tiet_tra_hang),
                        CONSTRAINT fk_spht_spct FOREIGN KEY (id_spct) REFERENCES san_pham_chi_tiet(id_spct)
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
