IF COL_LENGTH('hoa_don', 'id_xa_giao_hang') IS NULL
BEGIN
    ALTER TABLE hoa_don ADD id_xa_giao_hang INT NULL;
END;
GO

IF COL_LENGTH('hoa_don', 'dia_chi_giao_hang') IS NULL
BEGIN
    ALTER TABLE hoa_don ADD dia_chi_giao_hang NVARCHAR(255) NULL;
END;
GO

IF COL_LENGTH('hoa_don', 'phi_van_chuyen') IS NULL
BEGIN
    ALTER TABLE hoa_don ADD phi_van_chuyen DECIMAL(18,2) NOT NULL CONSTRAINT df_hoa_don_phi_van_chuyen DEFAULT 0;
END;
GO

IF OBJECT_ID('xa', 'U') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = 'fk_hoa_don_xa_giao_hang')
BEGIN
    ALTER TABLE hoa_don
    ADD CONSTRAINT fk_hoa_don_xa_giao_hang
    FOREIGN KEY (id_xa_giao_hang) REFERENCES xa(id_xa);
END;
GO

IF OBJECT_ID('tinh', 'U') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM tinh WHERE ten_tinh = N'Hà Nội')
BEGIN
    INSERT INTO tinh(ten_tinh) VALUES (N'Hà Nội');
END;
GO

IF OBJECT_ID('tinh', 'U') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM tinh WHERE ten_tinh = N'TP Hồ Chí Minh')
BEGIN
    INSERT INTO tinh(ten_tinh) VALUES (N'TP Hồ Chí Minh');
END;
GO

IF OBJECT_ID('tinh', 'U') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM tinh WHERE ten_tinh = N'Hưng Yên')
BEGIN
    INSERT INTO tinh(ten_tinh) VALUES (N'Hưng Yên');
END;
GO

DECLARE @haNoiId INT = (SELECT TOP 1 id_tinh FROM tinh WHERE ten_tinh = N'Hà Nội');
DECLARE @hcmId INT = (SELECT TOP 1 id_tinh FROM tinh WHERE ten_tinh = N'TP Hồ Chí Minh');
DECLARE @hungYenId INT = (SELECT TOP 1 id_tinh FROM tinh WHERE ten_tinh = N'Hưng Yên');

IF @haNoiId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM huyen WHERE id_tinh = @haNoiId AND ten_huyen = N'Cầu Giấy')
BEGIN
    INSERT INTO huyen(id_tinh, ten_huyen) VALUES (@haNoiId, N'Cầu Giấy');
END;

IF @haNoiId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM huyen WHERE id_tinh = @haNoiId AND ten_huyen = N'Đông Anh')
BEGIN
    INSERT INTO huyen(id_tinh, ten_huyen) VALUES (@haNoiId, N'Đông Anh');
END;

IF @hcmId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM huyen WHERE id_tinh = @hcmId AND ten_huyen = N'Quận 1')
BEGIN
    INSERT INTO huyen(id_tinh, ten_huyen) VALUES (@hcmId, N'Quận 1');
END;

IF @hcmId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM huyen WHERE id_tinh = @hcmId AND ten_huyen = N'Huyện Bình Chánh')
BEGIN
    INSERT INTO huyen(id_tinh, ten_huyen) VALUES (@hcmId, N'Huyện Bình Chánh');
END;

IF @hungYenId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM huyen WHERE id_tinh = @hungYenId AND ten_huyen = N'Văn Lâm')
BEGIN
    INSERT INTO huyen(id_tinh, ten_huyen) VALUES (@hungYenId, N'Văn Lâm');
END;
GO

DECLARE @cauGiayId INT = (SELECT TOP 1 id_huyen FROM huyen WHERE ten_huyen = N'Cầu Giấy');
DECLARE @dongAnhId INT = (SELECT TOP 1 id_huyen FROM huyen WHERE ten_huyen = N'Đông Anh');
DECLARE @quan1Id INT = (SELECT TOP 1 id_huyen FROM huyen WHERE ten_huyen = N'Quận 1');
DECLARE @binhChanhId INT = (SELECT TOP 1 id_huyen FROM huyen WHERE ten_huyen = N'Huyện Bình Chánh');
DECLARE @vanLamId INT = (
    SELECT TOP 1 huyen.id_huyen
    FROM huyen
    INNER JOIN tinh ON tinh.id_tinh = huyen.id_tinh
    WHERE tinh.ten_tinh = N'Hưng Yên'
      AND huyen.ten_huyen = N'Văn Lâm'
);

IF @cauGiayId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM xa WHERE id_huyen = @cauGiayId AND ten_xa = N'Dịch Vọng')
BEGIN
    INSERT INTO xa(id_huyen, ten_xa) VALUES (@cauGiayId, N'Dịch Vọng');
END;

IF @dongAnhId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM xa WHERE id_huyen = @dongAnhId AND ten_xa = N'Uy Nỗ')
BEGIN
    INSERT INTO xa(id_huyen, ten_xa) VALUES (@dongAnhId, N'Uy Nỗ');
END;

IF @quan1Id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM xa WHERE id_huyen = @quan1Id AND ten_xa = N'Bến Nghé')
BEGIN
    INSERT INTO xa(id_huyen, ten_xa) VALUES (@quan1Id, N'Bến Nghé');
END;

IF @binhChanhId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM xa WHERE id_huyen = @binhChanhId AND ten_xa = N'Bình Hưng')
BEGIN
    INSERT INTO xa(id_huyen, ten_xa) VALUES (@binhChanhId, N'Bình Hưng');
END;

IF @vanLamId IS NOT NULL AND NOT EXISTS (SELECT 1 FROM xa WHERE id_huyen = @vanLamId AND ten_xa = N'Đình Dù')
BEGIN
    INSERT INTO xa(id_huyen, ten_xa) VALUES (@vanLamId, N'Đình Dù');
END;
GO
