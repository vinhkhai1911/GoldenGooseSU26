IF COL_LENGTH('dbo.gio_hang_chi_tiet', 'don_gia') IS NULL
BEGIN
    ALTER TABLE dbo.gio_hang_chi_tiet
        ADD don_gia DECIMAL(18,2) NULL;
END;
GO
