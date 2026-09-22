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
public class ReturnRequestSchemaInitializer implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReturnRequestSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public ReturnRequestSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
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
                    IF OBJECT_ID('yeu_cau_tra_hang', 'U') IS NULL
                    BEGIN
                        CREATE TABLE yeu_cau_tra_hang (
                            id_yeu_cau_tra_hang INT IDENTITY(1,1) PRIMARY KEY,
                            ma_yeu_cau NVARCHAR(30) NOT NULL UNIQUE,
                            id_hoa_don INT NOT NULL,
                            id_nguoi_dung INT NULL,
                            ly_do NVARCHAR(100) NOT NULL,
                            ghi_chu NVARCHAR(1000) NULL,
                            duong_dan_minh_chung NVARCHAR(500) NULL,
                            trang_thai NVARCHAR(30) NOT NULL,
                            so_tien_hoan DECIMAL(18,2) NOT NULL CONSTRAINT DF_ycth_so_tien DEFAULT 0,
                            phuong_thuc_hoan NVARCHAR(100) NULL,
                            ly_do_tu_choi NVARCHAR(1000) NULL,
                            ket_qua_kiem_tra NVARCHAR(100) NULL,
                            ngay_tao DATETIME2 NOT NULL CONSTRAINT DF_ycth_ngay_tao DEFAULT SYSDATETIME(),
                            ngay_cap_nhat DATETIME2 NOT NULL CONSTRAINT DF_ycth_ngay_cap_nhat DEFAULT SYSDATETIME(),
                            CONSTRAINT FK_ycth_hoa_don FOREIGN KEY (id_hoa_don) REFERENCES hoa_don(id_hoa_don),
                            CONSTRAINT FK_ycth_nguoi_dung FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)
                        );
                    END
                    """);
            jdbcTemplate.execute("""
                    IF COL_LENGTH('dbo.yeu_cau_tra_hang', 'ngan_hang_hoan') IS NULL
                        ALTER TABLE dbo.yeu_cau_tra_hang ADD ngan_hang_hoan NVARCHAR(100) NULL;
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chi_tiet_tra_hang', 'U') IS NULL
                    BEGIN
                        CREATE TABLE chi_tiet_tra_hang (
                            id_chi_tiet_tra_hang INT IDENTITY(1,1) PRIMARY KEY,
                            id_yeu_cau_tra_hang INT NOT NULL,
                            id_hdct INT NOT NULL,
                            so_luong INT NOT NULL,
                            so_tien_hoan DECIMAL(18,2) NOT NULL CONSTRAINT DF_ctth_so_tien DEFAULT 0,
                            nhap_lai_kho BIT NOT NULL CONSTRAINT DF_ctth_nhap_lai_kho DEFAULT 1,
                            CONSTRAINT FK_ctth_ycth FOREIGN KEY (id_yeu_cau_tra_hang) REFERENCES yeu_cau_tra_hang(id_yeu_cau_tra_hang),
                            CONSTRAINT FK_ctth_hdct FOREIGN KEY (id_hdct) REFERENCES hoa_don_chi_tiet(id_hdct)
                        );
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('lich_su_tra_hang', 'U') IS NULL
                    BEGIN
                        CREATE TABLE lich_su_tra_hang (
                            id_lich_su_tra_hang INT IDENTITY(1,1) PRIMARY KEY,
                            id_yeu_cau_tra_hang INT NOT NULL,
                            trang_thai NVARCHAR(30) NOT NULL,
                            noi_dung NVARCHAR(1000) NULL,
                            ngay_tao DATETIME2 NOT NULL CONSTRAINT DF_lsth_ngay_tao DEFAULT SYSDATETIME(),
                            CONSTRAINT FK_lsth_ycth FOREIGN KEY (id_yeu_cau_tra_hang) REFERENCES yeu_cau_tra_hang(id_yeu_cau_tra_hang)
                        );
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('anh_minh_chung_tra_hang', 'U') IS NULL
                    BEGIN
                        CREATE TABLE anh_minh_chung_tra_hang (
                            id_anh_minh_chung INT IDENTITY(1,1) PRIMARY KEY,
                            id_yeu_cau_tra_hang INT NOT NULL,
                            duong_dan NVARCHAR(500) NOT NULL,
                            thu_tu INT NOT NULL,
                            ngay_tao DATETIME2 NOT NULL CONSTRAINT DF_amcth_ngay_tao DEFAULT SYSDATETIME(),
                            CONSTRAINT FK_amcth_ycth FOREIGN KEY (id_yeu_cau_tra_hang)
                                REFERENCES yeu_cau_tra_hang(id_yeu_cau_tra_hang)
                        );
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the khoi tao schema tra hang.", exception);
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
