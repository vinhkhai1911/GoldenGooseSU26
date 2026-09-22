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
public class ThongBaoSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ThongBaoSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public ThongBaoSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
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
                    IF OBJECT_ID('thong_bao', 'U') IS NULL
                    BEGIN
                        CREATE TABLE thong_bao (
                            id_thong_bao INT IDENTITY(1,1) PRIMARY KEY,
                            doi_tuong_nhan NVARCHAR(30) NOT NULL,
                            id_nguoi_dung INT NULL,
                            client_key NVARCHAR(64) NULL,
                            loai_thong_bao NVARCHAR(30) NOT NULL DEFAULT N'ORDER',
                            tieu_de NVARCHAR(180) NOT NULL,
                            noi_dung NVARCHAR(500) NOT NULL,
                            url NVARCHAR(255) NULL,
                            da_doc BIT NOT NULL DEFAULT 0,
                            ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
                            CONSTRAINT fk_thong_bao_nguoi_dung
                                FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)
                        );
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the khoi tao bang thong_bao.", exception);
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
