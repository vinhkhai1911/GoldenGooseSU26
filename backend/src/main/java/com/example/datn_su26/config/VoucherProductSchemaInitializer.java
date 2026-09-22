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
public class VoucherProductSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(VoucherProductSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public VoucherProductSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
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
                    IF OBJECT_ID('ma_giam_gia_san_pham_chi_tiet', 'U') IS NULL
                       AND OBJECT_ID('ma_giam_gia', 'U') IS NOT NULL
                       AND OBJECT_ID('san_pham_chi_tiet', 'U') IS NOT NULL
                    BEGIN
                        CREATE TABLE ma_giam_gia_san_pham_chi_tiet (
                            id_ma_giam_gia INT NOT NULL,
                            id_spct INT NOT NULL,
                            CONSTRAINT pk_ma_giam_gia_san_pham_chi_tiet PRIMARY KEY (id_ma_giam_gia, id_spct),
                            CONSTRAINT fk_mggspct_ma_giam_gia FOREIGN KEY (id_ma_giam_gia)
                                REFERENCES ma_giam_gia(id_ma_giam_gia),
                            CONSTRAINT fk_mggspct_san_pham_chi_tiet FOREIGN KEY (id_spct)
                                REFERENCES san_pham_chi_tiet(id_spct)
                        );
                    END

                    IF OBJECT_ID('ma_giam_gia_san_pham', 'U') IS NOT NULL
                       AND OBJECT_ID('ma_giam_gia_san_pham_chi_tiet', 'U') IS NOT NULL
                    BEGIN
                        INSERT INTO ma_giam_gia_san_pham_chi_tiet (id_ma_giam_gia, id_spct)
                        SELECT legacy.id_ma_giam_gia, variant.id_spct
                        FROM ma_giam_gia_san_pham legacy
                        JOIN san_pham_chi_tiet variant ON variant.id_san_pham = legacy.id_san_pham
                        WHERE NOT EXISTS (
                            SELECT 1
                            FROM ma_giam_gia_san_pham_chi_tiet currentMapping
                            WHERE currentMapping.id_ma_giam_gia = legacy.id_ma_giam_gia
                              AND currentMapping.id_spct = variant.id_spct
                        );
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the tao bang lien ket ma giam gia va bien the san pham.", exception);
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
