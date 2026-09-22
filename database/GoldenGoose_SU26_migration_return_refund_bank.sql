IF COL_LENGTH('dbo.yeu_cau_tra_hang', 'so_tai_khoan_hoan') IS NULL
BEGIN
    ALTER TABLE dbo.yeu_cau_tra_hang ADD so_tai_khoan_hoan NVARCHAR(50) NULL;
END;

IF COL_LENGTH('dbo.yeu_cau_tra_hang', 'ngan_hang_hoan') IS NULL
BEGIN
    ALTER TABLE dbo.yeu_cau_tra_hang ADD ngan_hang_hoan NVARCHAR(100) NULL;
END;

IF COL_LENGTH('dbo.yeu_cau_tra_hang', 'ten_chu_tai_khoan_hoan') IS NULL
BEGIN
    ALTER TABLE dbo.yeu_cau_tra_hang ADD ten_chu_tai_khoan_hoan NVARCHAR(150) NULL;
END;
