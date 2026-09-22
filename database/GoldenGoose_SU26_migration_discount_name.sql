/* Adds a display name to existing public discount vouchers without affecting used codes. */
IF COL_LENGTH('dbo.ma_giam_gia', 'ten_giam_gia') IS NULL
BEGIN
    ALTER TABLE dbo.ma_giam_gia ADD ten_giam_gia NVARCHAR(200) NULL;
END
GO

UPDATE dbo.ma_giam_gia
SET ten_giam_gia = ma_code
WHERE ten_giam_gia IS NULL OR LTRIM(RTRIM(ten_giam_gia)) = N'';
GO
