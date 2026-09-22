IF COL_LENGTH('dbo.dot_giam_gia', 'ma_dot') IS NULL
BEGIN
    ALTER TABLE dbo.dot_giam_gia ADD ma_dot NVARCHAR(50) NULL;
END
GO

UPDATE dbo.dot_giam_gia
SET ma_dot = CONCAT(N'DGG-', id_dot_giam_gia)
WHERE ma_dot IS NULL OR LTRIM(RTRIM(ma_dot)) = N'';
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_dot_giam_gia_ma_dot')
BEGIN
    CREATE UNIQUE INDEX UQ_dot_giam_gia_ma_dot ON dbo.dot_giam_gia(ma_dot);
END
GO
