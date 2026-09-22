CREATE DATABASE GoldenGooseSU26;
GO
USE GoldenGooseSU26;
GO

-- 1. VAI TRÒ
CREATE TABLE vai_tro (
    id_vai_tro INT IDENTITY PRIMARY KEY,
    ten_vai_tro NVARCHAR(50),
    trang_thai BIT DEFAULT 1
);
GO

-- 2. NƯỜI DÙNG
CREATE TABLE nguoi_dung (
    id_nguoi_dung INT IDENTITY PRIMARY KEY,
    id_vai_tro INT,
    ho_ten NVARCHAR(150),
    email NVARCHAR(150) UNIQUE,
    so_dien_thoai NVARCHAR(20),
    mat_khau NVARCHAR(255),
    trang_thai BIT DEFAULT 1,
    ngay_tao DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_vai_tro) REFERENCES vai_tro(id_vai_tro)
);
GO


-- 4. DANH MỤC (Thương hiệu giày)
CREATE TABLE hang (
    id_hang INT IDENTITY PRIMARY KEY,
    ten_hang NVARCHAR(150),
    trang_thai BIT DEFAULT 1
);
GO

-- 5. CHẤT LIỆU
CREATE TABLE chat_lieu (
    id_chat_lieu INT IDENTITY PRIMARY KEY,
    ten_chat_lieu NVARCHAR(150) NOT NULL UNIQUE,
    trang_thai BIT DEFAULT 1
);
GO

-- Chỉ kiểm tra trùng khi khách hàng đã nhập số điện thoại.
-- SQL Server cho phép nhiều giá trị NULL nhờ chỉ mục có điều kiện này.
CREATE UNIQUE INDEX UX_nguoi_dung_so_dien_thoai
ON nguoi_dung(so_dien_thoai)
WHERE so_dien_thoai IS NOT NULL;
GO

-- 6. SẢN PHẨM (Giày)
CREATE TABLE san_pham (
    id_san_pham INT IDENTITY PRIMARY KEY,
    id_hang INT,
    id_kieu_dang INT,
    ten_san_pham NVARCHAR(200),
    gia_goc DECIMAL(18,2),
    trang_thai BIT DEFAULT 1,
    FOREIGN KEY (id_hang) REFERENCES hang(id_hang)
);
GO

-- 6. HÌNH ẢNH SẢN PHẨM
CREATE TABLE hinh_anh_san_pham (
    id_hinh_anh INT IDENTITY PRIMARY KEY,
    id_san_pham INT,
    url NVARCHAR(255),
    trang_thai BIT DEFAULT 1,
    FOREIGN KEY (id_san_pham) REFERENCES san_pham(id_san_pham)
);
GO

-- 7. CÁC THUỘC TÍNH GIÀY
CREATE TABLE kich_thuoc (
    id_kich_thuoc INT IDENTITY PRIMARY KEY,
    ten_kich_thuoc NVARCHAR(50), -- Size: 39, 40, 41...
    trang_thai BIT DEFAULT 1
);
GO

CREATE TABLE mau_sac (
    id_mau_sac INT IDENTITY PRIMARY KEY,
    ten_mau NVARCHAR(50), -- Màu sắc
    trang_thai BIT DEFAULT 1
);
GO

CREATE TABLE kieu_dang (
    id_kieu_dang INT IDENTITY PRIMARY KEY,
    ten_kieu_dang NVARCHAR(100), -- Chỉ gồm: Cổ thấp / Cổ cao/ cổ vừa
    trang_thai BIT DEFAULT 1
);
GO

-- 8. GIÀY CHI TIẾT (BIẾN THỂ GIÀY)
CREATE TABLE san_pham_chi_tiet (
    id_spct INT IDENTITY PRIMARY KEY,
    id_san_pham INT,
    id_kich_thuoc INT,
    id_mau_sac INT,
    id_kieu_dang INT,
    id_chat_lieu INT,
    so_luong INT,
    gia_ban DECIMAL(18,2),
    trang_thai BIT DEFAULT 1,
    FOREIGN KEY (id_san_pham) REFERENCES san_pham(id_san_pham),
    FOREIGN KEY (id_kich_thuoc) REFERENCES kich_thuoc(id_kich_thuoc),
    FOREIGN KEY (id_mau_sac) REFERENCES mau_sac(id_mau_sac),
    FOREIGN KEY (id_kieu_dang) REFERENCES kieu_dang(id_kieu_dang),
    FOREIGN KEY (id_chat_lieu) REFERENCES chat_lieu(id_chat_lieu)
);
GO

-- 9. GIỎ HÀNG
CREATE TABLE gio_hang (
    id_gio_hang INT IDENTITY PRIMARY KEY,
    id_nguoi_dung INT,
    trang_thai NVARCHAR(30) DEFAULT 'DANG_SU_DUNG',
    ngay_tao DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)
);
GO

CREATE TABLE gio_hang_chi_tiet (
    id_ghct INT IDENTITY PRIMARY KEY,
    id_gio_hang INT,
    id_spct INT,
    so_luong INT,
    don_gia DECIMAL(18,2) NULL,
FOREIGN KEY (id_gio_hang) REFERENCES gio_hang(id_gio_hang),
    FOREIGN KEY (id_spct) REFERENCES san_pham_chi_tiet(id_spct)
);
GO

-- 10. KHUYẾN MÃI
CREATE TABLE ma_giam_gia (
    id_ma_giam_gia INT IDENTITY PRIMARY KEY,
    ma_code NVARCHAR(50) UNIQUE,
    ten_giam_gia NVARCHAR(200),
    loai_ma NVARCHAR(20) NOT NULL DEFAULT N'CONG_KHAI',
kieu_giam_gia NVARCHAR(20),
pham_vi_ap_dung NVARCHAR(20) NOT NULL DEFAULT N'HOA_DON',
gia_tri_giam DECIMAL(18,2),
    gia_tri_giam_toi_da DECIMAL(18,2),
    gia_tri_toi_thieu DECIMAL(18,2),
    so_luong INT,
    so_luong_da_dung INT DEFAULT 0,
    ngay_bat_dau DATETIME,
    ngay_ket_thuc DATETIME,
    trang_thai BIT DEFAULT 1
);
GO

CREATE TABLE ma_giam_gia_san_pham_chi_tiet (
    id_ma_giam_gia INT NOT NULL,
    id_spct INT NOT NULL,
    PRIMARY KEY (id_ma_giam_gia, id_spct),
    FOREIGN KEY (id_ma_giam_gia) REFERENCES ma_giam_gia(id_ma_giam_gia),
    FOREIGN KEY (id_spct) REFERENCES san_pham_chi_tiet(id_spct)
);
GO

CREATE TABLE dot_giam_gia (
    id_dot_giam_gia INT IDENTITY PRIMARY KEY,
    ma_dot NVARCHAR(50) UNIQUE,
    ten_dot NVARCHAR(150),
    kieu_giam_gia NVARCHAR(20),
    gia_tri_giam DECIMAL(18,2),
    ngay_bat_dau DATETIME,
    ngay_ket_thuc DATETIME,
    trang_thai BIT DEFAULT 1
);
GO

CREATE TABLE giam_gia_san_pham (
    id_giam_gia_san_pham INT IDENTITY PRIMARY KEY,
    id_dot_giam_gia INT,
    id_san_pham INT,
    trang_thai BIT DEFAULT 1,
    FOREIGN KEY (id_dot_giam_gia) REFERENCES dot_giam_gia(id_dot_giam_gia),
    FOREIGN KEY (id_san_pham) REFERENCES san_pham(id_san_pham)
);
GO

-- 11. HÓA ĐƠN
CREATE TABLE hoa_don (
    id_hoa_don INT IDENTITY PRIMARY KEY,
    id_nguoi_dung INT,
    id_ma_giam_gia INT NULL,
    id_xa_giao_hang INT NULL,
    dia_chi_giao_hang NVARCHAR(255) NULL,
    phi_van_chuyen DECIMAL(18,2) DEFAULT 0,
    tong_tien DECIMAL(18,2),
    trang_thai_don NVARCHAR(30) DEFAULT 'CHO_XAC_NHAN',
    ngay_tao DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung),
    FOREIGN KEY (id_ma_giam_gia) REFERENCES ma_giam_gia(id_ma_giam_gia)
);
GO

CREATE TABLE hoa_don_chi_tiet (
    id_hdct INT IDENTITY PRIMARY KEY,
    id_hoa_don INT,
    id_spct INT,
    so_luong INT,
    gia DECIMAL(18,2),
    FOREIGN KEY (id_hoa_don) REFERENCES hoa_don(id_hoa_don),
    FOREIGN KEY (id_spct) REFERENCES san_pham_chi_tiet(id_spct)
);
GO

-- 12. THANH TOÁN
CREATE TABLE pt_thanh_toan (
    id_pttt INT IDENTITY PRIMARY KEY,
    ten_pttt NVARCHAR(100),
    trang_thai BIT DEFAULT 1
);
GO

CREATE TABLE lich_su_thanh_toan (
    id_lstt INT IDENTITY PRIMARY KEY,
    id_hoa_don INT,
    id_pttt INT,
    so_tien DECIMAL(18,2),
    trang_thai_thanh_toan NVARCHAR(30),
    ngay_thanh_toan DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_hoa_don) REFERENCES hoa_don(id_hoa_don),
    FOREIGN KEY (id_pttt) REFERENCES pt_thanh_toan(id_pttt)
);
GO

-- 13. ĐỊA CHÍ VẬN CHUYỂN
CREATE TABLE tinh (
    id_tinh INT IDENTITY PRIMARY KEY,
    ten_tinh NVARCHAR(100),
    trang_thai BIT DEFAULT 1
);
GO

CREATE TABLE huyen (
    id_huyen INT IDENTITY PRIMARY KEY,
    id_tinh INT,
    ten_huyen NVARCHAR(100),
    trang_thai BIT DEFAULT 1,
    FOREIGN KEY (id_tinh) REFERENCES tinh(id_tinh)
);
GO

CREATE TABLE xa (
    id_xa INT IDENTITY PRIMARY KEY,
    id_huyen INT,
    ten_xa NVARCHAR(100),
    trang_thai BIT DEFAULT 1,
    FOREIGN KEY (id_huyen) REFERENCES huyen(id_huyen)
);
GO

ALTER TABLE san_pham
ADD FOREIGN KEY (id_kieu_dang) REFERENCES kieu_dang(id_kieu_dang);
GO

-- Một sản phẩm có thể thuộc nhiều hãng và có nhiều kiểu dáng.
CREATE TABLE san_pham_hang (
    id_san_pham INT NOT NULL,
    id_hang INT NOT NULL,
    PRIMARY KEY (id_san_pham, id_hang),
    FOREIGN KEY (id_san_pham) REFERENCES san_pham(id_san_pham),
    FOREIGN KEY (id_hang) REFERENCES hang(id_hang)
);
GO

CREATE TABLE dot_giam_gia_san_pham_chi_tiet (
    id_dot_giam_gia INT NOT NULL,
    id_spct INT NOT NULL,
    PRIMARY KEY (id_dot_giam_gia, id_spct),
    FOREIGN KEY (id_dot_giam_gia) REFERENCES dot_giam_gia(id_dot_giam_gia),
    FOREIGN KEY (id_spct) REFERENCES san_pham_chi_tiet(id_spct)
);
GO

CREATE TABLE ma_giam_gia_khach_hang (
    id_ma_giam_gia INT NOT NULL,
    id_nguoi_dung INT NOT NULL,
    PRIMARY KEY (id_ma_giam_gia, id_nguoi_dung),
    FOREIGN KEY (id_ma_giam_gia) REFERENCES ma_giam_gia(id_ma_giam_gia),
    FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung)
);
GO

CREATE TABLE san_pham_kieu_dang (
    id_san_pham INT NOT NULL,
    id_kieu_dang INT NOT NULL,
    PRIMARY KEY (id_san_pham, id_kieu_dang),
    FOREIGN KEY (id_san_pham) REFERENCES san_pham(id_san_pham),
    FOREIGN KEY (id_kieu_dang) REFERENCES kieu_dang(id_kieu_dang)
);
GO

ALTER TABLE hoa_don
ADD CONSTRAINT fk_hoa_don_xa_giao_hang
FOREIGN KEY (id_xa_giao_hang) REFERENCES xa(id_xa);
GO

CREATE TABLE dia_chi_van_chuyen (
    id_dia_chi INT IDENTITY PRIMARY KEY,
    id_nguoi_dung INT,
    id_xa INT,
dia_chi_chi_tiet NVARCHAR(255),
so_dien_thoai NVARCHAR(20),
    trang_thai BIT DEFAULT 1,
    FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung),
    FOREIGN KEY (id_xa) REFERENCES xa(id_xa)
);
GO

-- 14. LỊCH SỬ & ĐỔI TRẢ
CREATE TABLE lich_su_su_dung_ma_giam_gia (
id_ls INT IDENTITY PRIMARY KEY,
id_ma_giam_gia INT,
    id_hoa_don INT,
    ngay_su_dung DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_ma_giam_gia) REFERENCES ma_giam_gia(id_ma_giam_gia),
    FOREIGN KEY (id_hoa_don) REFERENCES hoa_don(id_hoa_don)
);
GO

CREATE TABLE lich_su_hoa_don (
    id_ls_hd INT IDENTITY PRIMARY KEY,
    id_hoa_don INT,
    trang_thai NVARCHAR(30),
    ngay_cap_nhat DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_hoa_don) REFERENCES hoa_don(id_hoa_don)
);
GO

CREATE TABLE doi_tra (
    id_doi_tra INT IDENTITY PRIMARY KEY,
    id_hoa_don INT,
    ly_do NVARCHAR(255),
    trang_thai NVARCHAR(30),
    ngay_yeu_cau DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_hoa_don) REFERENCES hoa_don(id_hoa_don)
);
GO

--thêm bảng chăm soc kh --


-- ==================== CHÈN DỮ LIỆU MẪU CHUẨN ====================

INSERT INTO vai_tro (ten_vai_tro) VALUES (N'ADMIN'), (N'NHÂN VIÊN'), (N'KHÁCH HÀNG');
GO

INSERT INTO nguoi_dung (id_vai_tro, ho_ten, email, mat_khau) VALUES
(1, N'Admin Gold Goose', 'admin@goldgoose.com', '$2a$10$GTTiodYaKVlVT4ct4a3UX.lB5zjeLjAoESaTEUF1ZVf5PPYNH6mT2'), 
(3, N'Khách hàng C', 'khachhangc@gmail.com', '$2a$10$GTTiodYaKVlVT4ct4a3UX.lB5zjeLjAoESaTEUF1ZVf5PPYNH6mT2'),
(2, N'Nhân viên BeeSport', 'nhanvien@beesport.com', '$2a$10$GTTiodYaKVlVT4ct4a3UX.lB5zjeLjAoESaTEUF1ZVf5PPYNH6mT2');
GO

INSERT INTO hang (ten_hang) VALUES (N'Nike'), (N'Adidas'), (N'Jordan');
GO

INSERT INTO san_pham (id_hang, ten_san_pham, gia_goc) VALUES
(1, N'Giày Air Force 1 07', 2900000),
(3, N'Giày Air Jordan 1 High', 4500000);
GO

INSERT INTO kich_thuoc (ten_kich_thuoc) VALUES (N'39'), (N'40'), (N'41'), (N'42'), (N'43');
GO

INSERT INTO mau_sac (ten_mau) VALUES (N'Trắng'), (N'Đen'), (N'Đỏ Đen');
GO

-- Kiểu dáng chỉ giữ lại 2 dòng như yêu cầu
INSERT INTO kieu_dang (ten_kieu_dang) VALUES (N'Cổ thấp'), (N'Cổ cao');
GO

UPDATE san_pham SET id_kieu_dang = 1 WHERE id_san_pham = 1;
UPDATE san_pham SET id_kieu_dang = 2 WHERE id_san_pham = 2;
GO

INSERT INTO san_pham_hang (id_san_pham, id_hang)
SELECT id_san_pham, id_hang FROM san_pham WHERE id_hang IS NOT NULL;

INSERT INTO san_pham_kieu_dang (id_san_pham, id_kieu_dang)
SELECT id_san_pham, id_kieu_dang FROM san_pham WHERE id_kieu_dang IS NOT NULL;
GO

-- Chèn biến thể sản phẩm chi tiết tương ứng với id_kieu_dang (1: Cổ thấp, 2: Cổ cao)
INSERT INTO san_pham_chi_tiet (id_san_pham, id_kich_thuoc, id_mau_sac, id_kieu_dang, so_luong, gia_ban) VALUES
(1, 2, 1, 1, 50, 2700000), -- AF1 - Size 40 - Màu Trắng - Cổ thấp
(2, 3, 3, 2, 20, 4300000); -- Jordan 1 - Size 41 - Màu Đỏ Đen - Cổ cao
GO

INSERT INTO gio_hang (id_nguoi_dung) VALUES (2);
GO

INSERT INTO gio_hang_chi_tiet (id_gio_hang, id_spct, so_luong) VALUES (1, 1, 1);
GO

INSERT INTO ma_giam_gia (ma_code, kieu_giam_gia, gia_tri_giam, gia_tri_giam_toi_da, gia_tri_toi_thieu, so_luong, ngay_bat_dau, ngay_ket_thuc) VALUES
('SNEAKER100K', 'AMOUNT', 100000, 100000, 2000000, 50, GETDATE(), DATEADD(DAY, 30, GETDATE()));
GO

INSERT INTO hoa_don (id_nguoi_dung, id_ma_giam_gia, tong_tien) VALUES (2, 1, 2600000);
GO

INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_spct, so_luong, gia) VALUES (1, 1, 1, 2700000);
GO
INSERT INTO pt_thanh_toan (ten_pttt) VALUES (N'Thanh toán khi nhận hàng (COD)'), (N'Chuyển khoản');
GO

INSERT INTO lich_su_thanh_toan (id_hoa_don, id_pttt, so_tien, trang_thai_thanh_toan) VALUES (1, 2, 2600000, N'DA_THANH_TOAN');
GO
INSERT INTO tinh(ten_tinh)
VALUES (N'Hà Nội');

INSERT INTO tinh(ten_tinh)
VALUES (N'TP Hồ Chí Minh');

INSERT INTO huyen(id_tinh,ten_huyen)
VALUES (1,N'Cầu Giấy');

INSERT INTO huyen(id_tinh,ten_huyen)
VALUES
(1,N'Đông Anh'),
(2,N'Quận 1'),
(2,N'Huyện Bình Chánh');

INSERT INTO xa(id_huyen,ten_xa)
VALUES (1,N'Dịch Vọng');

INSERT INTO xa(id_huyen,ten_xa)
VALUES
(2,N'Uy Nỗ'),
(3,N'Bến Nghé'),
(4,N'Bình Hưng');

INSERT INTO dia_chi_van_chuyen
(id_nguoi_dung,id_xa,dia_chi_chi_tiet)
VALUES
(2,1,N'Số 1 Trần Thái Tông');
-- ==================== HÌNH ẢNH SẢN PHẨM ====================

INSERT INTO hinh_anh_san_pham (id_san_pham, url)
VALUES
(1, '/uploads/san-pham/8395b988-2652-4a27-bcca-fe479bc176d3.webp'),
(2, '/uploads/san-pham/1e078b20-8560-47aa-af7e-0c530176eaf0.jpg');
GO


-- ==================== ĐỢT GIẢM GIÁ ====================

INSERT INTO dot_giam_gia
(ma_dot, ten_dot, kieu_giam_gia, gia_tri_giam, ngay_bat_dau, ngay_ket_thuc)
VALUES
(N'DGG-HE2026', N'Sale Hè 2026', 'PERCENT', 10,
GETDATE(), DATEADD(DAY, 30, GETDATE())),

(N'DGG-BLACKFRIDAY2026', N'Black Friday 2026', 'AMOUNT', 500000,
DATEADD(DAY, 60, GETDATE()),
DATEADD(DAY, 67, GETDATE()));
GO


-- ==================== GIẢM GIÁ SẢN PHẨM ====================

INSERT INTO giam_gia_san_pham
(id_dot_giam_gia, id_san_pham)
VALUES
(1, 1),
(1, 2),
(2, 2);
GO


-- ==================== LỊCH SỬ SỬ DỤNG MÃ GIẢM GIÁ ====================

INSERT INTO lich_su_su_dung_ma_giam_gia
(id_ma_giam_gia, id_hoa_don)
VALUES
(1, 1);
GO


-- ==================== LỊCH SỬ HÓA ĐƠN ====================

INSERT INTO lich_su_hoa_don
(id_hoa_don, trang_thai)
VALUES
(1, N'CHO_XAC_NHAN'),

(1, N'DA_XAC_NHAN'),

(1, N'DANG_GIAO'),

(1, N'DA_GIAO'),

(1, N'DA_THANH_TOAN');
GO


-- ==================== ĐỔI TRẢ ====================

INSERT INTO doi_tra
(id_hoa_don, ly_do, trang_thai)
VALUES
(1,
N'Khách muốn đổi sang size 41',
N'CHO_XU_LY');
GO


-- ==================== ĐỊA CHỈ GIAO HÀNG BỔ SUNG ====================

INSERT INTO tinh (ten_tinh)
VALUES
(N'Hồ Chí Minh'),
(N'Đà Nẵng');
GO

INSERT INTO huyen (id_tinh, ten_huyen)
VALUES
(2, N'Quận 1'),
(3, N'Hải Châu');
GO

INSERT INTO xa (id_huyen, ten_xa)
VALUES
(2, N'Bến Nghé'),
(3, N'Thạch Thang');
GO
-- ==================== THÊM MÃ GIẢM GIÁ ====================

INSERT INTO ma_giam_gia
(ma_code, kieu_giam_gia, gia_tri_giam,
gia_tri_giam_toi_da, gia_tri_toi_thieu,
so_luong, ngay_bat_dau, ngay_ket_thuc)
VALUES
('WELCOME10', 'PERCENT', 10,
300000, 1000000,
100, GETDATE(),
DATEADD(DAY, 90, GETDATE())),

('GG200K', 'AMOUNT', 200000,
200000, 3000000,
50, GETDATE(),
DATEADD(DAY, 60, GETDATE()));
GO


-- ==================== THÊM PHƯƠNG THỨC THANH TOÁN ====================

INSERT INTO pt_thanh_toan (ten_pttt)
VALUES
(N'VNPay'),
(N'MoMo');
GO

-- ==================== ĐỊA CHỈ NGOẠI THÀNH TEST PHÍ 50K ====================

IF NOT EXISTS (SELECT 1 FROM tinh WHERE ten_tinh = N'Hưng Yên')
BEGIN
    INSERT INTO tinh(ten_tinh, trang_thai) VALUES (N'Hưng Yên', 1);
END;
GO

DECLARE @hungYenId INT = (SELECT TOP 1 id_tinh FROM tinh WHERE ten_tinh = N'Hưng Yên');

IF @hungYenId IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM huyen WHERE id_tinh = @hungYenId AND ten_huyen = N'Văn Lâm')
BEGIN
    INSERT INTO huyen(id_tinh, ten_huyen, trang_thai) VALUES (@hungYenId, N'Văn Lâm', 1);
END;
GO

DECLARE @vanLamId INT = (
    SELECT TOP 1 huyen.id_huyen
    FROM huyen
    INNER JOIN tinh ON tinh.id_tinh = huyen.id_tinh
    WHERE tinh.ten_tinh = N'Hưng Yên'
      AND huyen.ten_huyen = N'Văn Lâm'
);

IF @vanLamId IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM xa WHERE id_huyen = @vanLamId AND ten_xa = N'Đình Dù')
BEGIN
    INSERT INTO xa(id_huyen, ten_xa, trang_thai) VALUES (@vanLamId, N'Đình Dù', 1);
END;
GO
