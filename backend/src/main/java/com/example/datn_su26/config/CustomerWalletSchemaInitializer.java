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
public class CustomerWalletSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerWalletSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public CustomerWalletSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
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

        try {
            jdbcTemplate.execute("""
                    IF COL_LENGTH('nguoi_dung', 'so_du') IS NULL
                    BEGIN
                        ALTER TABLE nguoi_dung ADD so_du DECIMAL(18, 2) NOT NULL CONSTRAINT DF_nguoi_dung_so_du DEFAULT 0;
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('nap_tien', 'U') IS NULL
                    BEGIN
                        CREATE TABLE nap_tien (
                            id_nap_tien INT IDENTITY(1,1) PRIMARY KEY,
                            ma_don NVARCHAR(20) NOT NULL UNIQUE,
                            id_nguoi_dung INT NOT NULL,
                            so_tien DECIMAL(18, 2) NOT NULL CONSTRAINT DF_nap_tien_so_tien DEFAULT 0,
                            cong_thanh_toan NVARCHAR(150) NOT NULL,
                            trang_thai NVARCHAR(30) NOT NULL,
                            ngay_tao DATETIME2 NOT NULL CONSTRAINT DF_nap_tien_ngay_tao DEFAULT SYSDATETIME(),
                            CONSTRAINT FK_nap_tien_nguoi_dung
                                FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)
                        );
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('rut_tien', 'U') IS NULL
                    BEGIN
                        CREATE TABLE rut_tien (
                            id_rut_tien INT IDENTITY(1,1) PRIMARY KEY,
                            ma_yeu_cau NVARCHAR(30) NOT NULL UNIQUE,
                            id_nguoi_dung INT NOT NULL,
                            so_tien DECIMAL(18,2) NOT NULL,
                            ten_ngan_hang NVARCHAR(150) NOT NULL,
                            so_tai_khoan NVARCHAR(50) NOT NULL,
                            chu_tai_khoan NVARCHAR(150) NOT NULL,
                            trang_thai NVARCHAR(30) NOT NULL,
                            ly_do_tu_choi NVARCHAR(500) NULL,
                            ngay_tao DATETIME2 NOT NULL CONSTRAINT DF_rut_tien_ngay_tao DEFAULT SYSDATETIME(),
                            ngay_xu_ly DATETIME2 NULL,
                            CONSTRAINT FK_rut_tien_nguoi_dung FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)
                        );
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the khoi tao schema vi khach hang.", exception);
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
