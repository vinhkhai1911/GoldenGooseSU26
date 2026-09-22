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
        addColumnIfMissing("sdt_nguoi_nhan", "NVARCHAR(20) NULL");
        addShippingFeeColumnIfMissing();
        addInvoiceShippingDetailColumns();
        createShippingConfigurationTables();
        addShippingAddressForeignKeyIfMissing();
        createCustomerShippingAddressTableIfMissing();
        addCustomerShippingAddressPhoneColumnIfMissing();
        seedAllProvinces();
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

    private void addInvoiceShippingDetailColumns() {
        addColumnIfMissing("phi_van_chuyen_goc", "DECIMAL(18,2) NOT NULL CONSTRAINT df_hd_phi_van_chuyen_goc DEFAULT 0");
        addColumnIfMissing("giam_phi_van_chuyen", "DECIMAL(18,2) NOT NULL CONSTRAINT df_hd_giam_phi_van_chuyen DEFAULT 0");
        addColumnIfMissing("phuong_thuc_van_chuyen", "NVARCHAR(30) NULL");
        addColumnIfMissing("don_vi_van_chuyen", "NVARCHAR(100) NULL");
        addColumnIfMissing("ma_van_don", "NVARCHAR(80) NULL");
        addColumnIfMissing("ngay_giao_du_kien", "DATETIME NULL");
    }

    private void createShippingConfigurationTables() {
        jdbcTemplate.execute("""
                IF OBJECT_ID('cau_hinh_van_chuyen', 'U') IS NULL
                CREATE TABLE cau_hinh_van_chuyen (
                    id_cau_hinh INT IDENTITY PRIMARY KEY, ma_khu_vuc NVARCHAR(30) NOT NULL UNIQUE,
                    ten_khu_vuc NVARCHAR(120) NOT NULL, phi_tieu_chuan DECIMAL(18,2) NOT NULL,
                    phi_giao_nhanh DECIMAL(18,2) NOT NULL, so_ngay_toi_thieu INT NOT NULL,
                    so_ngay_toi_da INT NOT NULL, trang_thai BIT NOT NULL DEFAULT 1);
                IF NOT EXISTS (SELECT 1 FROM cau_hinh_van_chuyen)
                INSERT INTO cau_hinh_van_chuyen(ma_khu_vuc, ten_khu_vuc, phi_tieu_chuan, phi_giao_nhanh, so_ngay_toi_thieu, so_ngay_toi_da, trang_thai) VALUES
                ('HA_NOI_NOI_THANH', N'Nội thành Hà Nội', 20000, 35000, 1, 2, 1),
                ('HA_NOI_NGOAI_THANH', N'Ngoại thành Hà Nội', 30000, 45000, 2, 3, 1),
                ('MIEN_BAC', N'Các tỉnh miền Bắc', 35000, 50000, 3, 5, 1),
                ('MIEN_TRUNG', N'Miền Trung', 40000, 55000, 3, 6, 1),
                ('MIEN_NAM', N'Miền Nam', 45000, 60000, 4, 7, 1);
                """);
        jdbcTemplate.execute("""
                IF OBJECT_ID('voucher_van_chuyen', 'U') IS NULL
                CREATE TABLE voucher_van_chuyen (
                    id_voucher_van_chuyen INT IDENTITY PRIMARY KEY, ma_code NVARCHAR(50) NOT NULL UNIQUE,
                    gia_tri_giam DECIMAL(18,2) NOT NULL, gia_tri_don_toi_thieu DECIMAL(18,2) NOT NULL DEFAULT 0,
                    ngay_bat_dau DATETIME NULL, ngay_ket_thuc DATETIME NULL, trang_thai BIT NOT NULL DEFAULT 1);
                IF NOT EXISTS (SELECT 1 FROM voucher_van_chuyen WHERE ma_code = 'FREESHIP20')
                INSERT INTO voucher_van_chuyen(ma_code, gia_tri_giam, gia_tri_don_toi_thieu, trang_thai)
                VALUES ('FREESHIP20', 20000, 0, 1);
                """);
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
                            so_dien_thoai NVARCHAR(20),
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

    private void addCustomerShippingAddressPhoneColumnIfMissing() {
        try {
            jdbcTemplate.execute("""
                    IF OBJECT_ID('dia_chi_van_chuyen', 'U') IS NOT NULL
                       AND COL_LENGTH('dia_chi_van_chuyen', 'so_dien_thoai') IS NULL
                    BEGIN
                        ALTER TABLE dia_chi_van_chuyen ADD so_dien_thoai NVARCHAR(20) NULL;
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them cot so_dien_thoai vao bang dia_chi_van_chuyen.", exception);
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

    private void seedAllProvinces() {
        try {
            jdbcTemplate.execute("""
                    IF OBJECT_ID('tinh', 'U') IS NOT NULL
                    BEGIN
                        DECLARE @provinces TABLE (ten_tinh NVARCHAR(100));
                        INSERT INTO @provinces(ten_tinh) VALUES
                        (N'Hà Nội'), (N'Hà Giang'), (N'Cao Bằng'), (N'Bắc Kạn'), (N'Tuyên Quang'),
                        (N'Lào Cai'), (N'Điện Biên'), (N'Lai Châu'), (N'Sơn La'), (N'Yên Bái'),
                        (N'Hòa Bình'), (N'Thái Nguyên'), (N'Lạng Sơn'), (N'Quảng Ninh'), (N'Bắc Giang'),
                        (N'Phú Thọ'), (N'Vĩnh Phúc'), (N'Bắc Ninh'), (N'Hải Dương'), (N'Hải Phòng'),
                        (N'Hưng Yên'), (N'Thái Bình'), (N'Hà Nam'), (N'Nam Định'), (N'Ninh Bình'),
                        (N'Thanh Hóa'), (N'Nghệ An'), (N'Hà Tĩnh'), (N'Quảng Bình'), (N'Quảng Trị'),
                        (N'Thừa Thiên Huế'), (N'Đà Nẵng'), (N'Quảng Nam'), (N'Quảng Ngãi'), (N'Bình Định'),
                        (N'Phú Yên'), (N'Khánh Hòa'), (N'Ninh Thuận'), (N'Bình Thuận'), (N'Kon Tum'),
                        (N'Gia Lai'), (N'Đắk Lắk'), (N'Đắk Nông'), (N'Lâm Đồng'), (N'Bình Phước'),
                        (N'Tây Ninh'), (N'Bình Dương'), (N'Đồng Nai'), (N'Bà Rịa - Vũng Tàu'), (N'TP Hồ Chí Minh'),
                        (N'Long An'), (N'Tiền Giang'), (N'Bến Tre'), (N'Trà Vinh'), (N'Vĩnh Long'),
                        (N'Đồng Tháp'), (N'An Giang'), (N'Kiên Giang'), (N'Cần Thơ'), (N'Hậu Giang'),
                        (N'Sóc Trăng'), (N'Bạc Liêu'), (N'Cà Mau');
                        INSERT INTO tinh(ten_tinh, trang_thai)
                        SELECT source.ten_tinh, 1 FROM @provinces source
                        WHERE NOT EXISTS (SELECT 1 FROM tinh target WHERE target.ten_tinh = source.ten_tinh);
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them danh sach tinh thanh.", exception);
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
