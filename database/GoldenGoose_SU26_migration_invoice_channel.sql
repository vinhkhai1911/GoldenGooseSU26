IF COL_LENGTH('dbo.hoa_don', 'kenh_ban') IS NULL
BEGIN
    ALTER TABLE dbo.hoa_don ADD kenh_ban NVARCHAR(20) NULL;
END
GO

UPDATE dbo.hoa_don
SET kenh_ban = CASE
    WHEN client_key_khach_le IS NOT NULL AND LTRIM(RTRIM(client_key_khach_le)) <> '' THEN N'ONLINE'
    WHEN ten_khach_le IS NOT NULL OR email_khach_le IS NOT NULL OR sdt_khach_le IS NOT NULL THEN N'TAI_QUAY'
    WHEN id_xa_giao_hang IS NOT NULL
         OR (dia_chi_giao_hang IS NOT NULL AND LTRIM(RTRIM(dia_chi_giao_hang)) <> '') THEN N'ONLINE'
    ELSE N'TAI_QUAY'
END
WHERE kenh_ban IS NULL OR LTRIM(RTRIM(kenh_ban)) = '';
GO
