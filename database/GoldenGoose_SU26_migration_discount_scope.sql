-- Phan biet ma giam gia theo hoa don va giam truc tiep cho san pham.
IF COL_LENGTH('dbo.ma_giam_gia', 'pham_vi_ap_dung') IS NULL
BEGIN
    ALTER TABLE dbo.ma_giam_gia
        ADD pham_vi_ap_dung NVARCHAR(20) NOT NULL
            CONSTRAINT DF_ma_giam_gia_pham_vi_ap_dung DEFAULT N'HOA_DON';
END;
GO

UPDATE dbo.ma_giam_gia
SET pham_vi_ap_dung = N'HOA_DON'
WHERE pham_vi_ap_dung IS NULL;
GO
