-- SQL Server: cấu hình phí vận chuyển và voucher mẫu.
-- Ứng dụng tự thực thi logic tương đương trong ShippingSchemaInitializer khi khởi động.
CREATE TABLE cau_hinh_van_chuyen (
    id_cau_hinh INT IDENTITY PRIMARY KEY, ma_khu_vuc NVARCHAR(30) NOT NULL UNIQUE,
    ten_khu_vuc NVARCHAR(120) NOT NULL, phi_tieu_chuan DECIMAL(18,2) NOT NULL,
    phi_giao_nhanh DECIMAL(18,2) NOT NULL, so_ngay_toi_thieu INT NOT NULL,
    so_ngay_toi_da INT NOT NULL, trang_thai BIT NOT NULL DEFAULT 1
);
CREATE TABLE voucher_van_chuyen (
    id_voucher_van_chuyen INT IDENTITY PRIMARY KEY, ma_code NVARCHAR(50) NOT NULL UNIQUE,
    gia_tri_giam DECIMAL(18,2) NOT NULL, gia_tri_don_toi_thieu DECIMAL(18,2) NOT NULL DEFAULT 0,
    ngay_bat_dau DATETIME NULL, ngay_ket_thuc DATETIME NULL, trang_thai BIT NOT NULL DEFAULT 1
);
INSERT INTO voucher_van_chuyen(ma_code, gia_tri_giam, gia_tri_don_toi_thieu, trang_thai)
VALUES ('FREESHIP20', 20000, 0, 1);
