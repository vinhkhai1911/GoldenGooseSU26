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
public class ShippingSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ShippingSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public ShippingSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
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

        addColumnIfMissing("id_xa_giao_hang", "INT NULL");
        addColumnIfMissing("dia_chi_giao_hang", "NVARCHAR(255) NULL");
        addShippingFeeColumnIfMissing();
        addShippingAddressForeignKeyIfMissing();
        createCustomerShippingAddressTableIfMissing();
        seedShippingAddressData();
    }

    private void addColumnIfMissing(String columnName, String columnDefinition) {
        try {
            jdbcTemplate.execute("""
                    IF COL_LENGTH('hoa_don', '%s') IS NULL
                    BEGIN
                        ALTER TABLE hoa_don ADD %s %s;
                    END
                    """.formatted(columnName, columnName, columnDefinition));
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them cot {} vao bang hoa_don.", columnName, exception);
        }
    }

    private void addShippingFeeColumnIfMissing() {
        try {
            jdbcTemplate.execute("""
                    IF COL_LENGTH('hoa_don', 'phi_van_chuyen') IS NULL
                    BEGIN
                        ALTER TABLE hoa_don
                        ADD phi_van_chuyen DECIMAL(18,2) NOT NULL
                            CONSTRAINT df_hoa_don_phi_van_chuyen DEFAULT 0;
                    END
                    """);
            jdbcTemplate.execute("""
                    IF COL_LENGTH('hoa_don', 'phi_van_chuyen') IS NOT NULL
                    BEGIN
                        UPDATE hoa_don
                        SET phi_van_chuyen = 0
                        WHERE phi_van_chuyen IS NULL;
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them cot phi_van_chuyen vao bang hoa_don.", exception);
        }
    }

    private void addShippingAddressForeignKeyIfMissing() {
        try {
            jdbcTemplate.execute("""
                    IF COL_LENGTH('hoa_don', 'id_xa_giao_hang') IS NOT NULL
                       AND OBJECT_ID('xa', 'U') IS NOT NULL
                       AND NOT EXISTS (
                           SELECT 1
                           FROM sys.foreign_keys
                           WHERE name = 'fk_hoa_don_xa_giao_hang'
                       )
                    BEGIN
                        ALTER TABLE hoa_don
                        ADD CONSTRAINT fk_hoa_don_xa_giao_hang
                        FOREIGN KEY (id_xa_giao_hang) REFERENCES xa(id_xa);
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them khoa ngoai fk_hoa_don_xa_giao_hang.", exception);
        }
    }

    private void createCustomerShippingAddressTableIfMissing() {
        try {
            jdbcTemplate.execute("""
                    IF OBJECT_ID('dia_chi_van_chuyen', 'U') IS NULL
                       AND OBJECT_ID('nguoi_dung', 'U') IS NOT NULL
                       AND OBJECT_ID('xa', 'U') IS NOT NULL
                    BEGIN
                        CREATE TABLE dia_chi_van_chuyen (
                            id_dia_chi INT IDENTITY PRIMARY KEY,
                            id_nguoi_dung INT,
                            id_xa INT,
                            dia_chi_chi_tiet NVARCHAR(255),
                            trang_thai BIT DEFAULT 1,
                            CONSTRAINT fk_dia_chi_van_chuyen_nguoi_dung
                                FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung),
                            CONSTRAINT fk_dia_chi_van_chuyen_xa
                                FOREIGN KEY (id_xa) REFERENCES xa(id_xa)
                        );
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the tao bang dia_chi_van_chuyen.", exception);
        }
    }

    private void seedShippingAddressData() {
        try {
            jdbcTemplate.execute("""
                    IF OBJECT_ID('tinh', 'U') IS NOT NULL
                       AND NOT EXISTS (SELECT 1 FROM tinh WHERE ten_tinh = N'Hưng Yên')
                    BEGIN
                        INSERT INTO tinh(ten_tinh, trang_thai) VALUES (N'Hưng Yên', 1);
                    END
                    """);
            jdbcTemplate.execute("""
                    DECLARE @hungYenId INT = (SELECT TOP 1 id_tinh FROM tinh WHERE ten_tinh = N'Hưng Yên');

                    IF @hungYenId IS NOT NULL
                       AND OBJECT_ID('huyen', 'U') IS NOT NULL
                       AND NOT EXISTS (
                           SELECT 1 FROM huyen
                           WHERE id_tinh = @hungYenId AND ten_huyen = N'Văn Lâm'
                       )
                    BEGIN
                        INSERT INTO huyen(id_tinh, ten_huyen, trang_thai)
                        VALUES (@hungYenId, N'Văn Lâm', 1);
                    END
                    """);
            jdbcTemplate.execute("""
                    DECLARE @vanLamId INT = (
                        SELECT TOP 1 huyen.id_huyen
                        FROM huyen
                        INNER JOIN tinh ON tinh.id_tinh = huyen.id_tinh
                        WHERE tinh.ten_tinh = N'Hưng Yên'
                          AND huyen.ten_huyen = N'Văn Lâm'
                    );

                    IF @vanLamId IS NOT NULL
                       AND OBJECT_ID('xa', 'U') IS NOT NULL
                       AND NOT EXISTS (
                           SELECT 1 FROM xa
                           WHERE id_huyen = @vanLamId AND ten_xa = N'Đình Dù'
                       )
                    BEGIN
                        INSERT INTO xa(id_huyen, ten_xa, trang_thai)
                        VALUES (@vanLamId, N'Đình Dù', 1);
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them du lieu dia chi giao hang mau.", exception);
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
