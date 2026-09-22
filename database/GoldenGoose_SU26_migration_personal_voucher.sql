IF COL_LENGTH('dbo.ma_giam_gia', 'loai_ma') IS NULL
BEGIN
    ALTER TABLE dbo.ma_giam_gia ADD loai_ma NVARCHAR(20) NOT NULL CONSTRAINT DF_ma_giam_gia_loai_ma DEFAULT N'CONG_KHAI';
END
GO

UPDATE dbo.ma_giam_gia SET loai_ma = N'CONG_KHAI' WHERE loai_ma IS NULL OR LTRIM(RTRIM(loai_ma)) = N'';
GO

IF OBJECT_ID('dbo.ma_giam_gia_khach_hang', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.ma_giam_gia_khach_hang (
        id_ma_giam_gia INT NOT NULL,
        id_nguoi_dung INT NOT NULL,
        CONSTRAINT PK_ma_giam_gia_khach_hang PRIMARY KEY (id_ma_giam_gia, id_nguoi_dung),
        CONSTRAINT FK_mggkh_ma_giam_gia FOREIGN KEY (id_ma_giam_gia) REFERENCES dbo.ma_giam_gia(id_ma_giam_gia),
        CONSTRAINT FK_mggkh_nguoi_dung FOREIGN KEY (id_nguoi_dung) REFERENCES dbo.nguoi_dung(id_nguoi_dung)
    );
END
GO
