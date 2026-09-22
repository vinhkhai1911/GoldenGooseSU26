-- Luu so dien thoai nguoi nhan theo tung dia chi va theo don hang online.
IF COL_LENGTH('dbo.dia_chi_van_chuyen', 'so_dien_thoai') IS NULL
BEGIN
    ALTER TABLE dbo.dia_chi_van_chuyen ADD so_dien_thoai NVARCHAR(20) NULL;
END;
GO

IF COL_LENGTH('dbo.hoa_don', 'sdt_nguoi_nhan') IS NULL
BEGIN
    ALTER TABLE dbo.hoa_don ADD sdt_nguoi_nhan NVARCHAR(20) NULL;
END;
GO
