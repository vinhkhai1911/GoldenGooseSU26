IF COL_LENGTH(N'dbo.san_pham', N'chat_lieu') IS NULL
BEGIN
    ALTER TABLE dbo.san_pham ADD chat_lieu NVARCHAR(150) NULL;
END;

GO

-- Giá trị gợi ý cho dữ liệu cũ; admin có thể cập nhật lại theo sản phẩm thực tế.
-- NCHAR keeps this migration safe when executed by SQLCMD with a non-UTF-8 code page.
DECLARE @default_material NVARCHAR(150) = N'Ch' + NCHAR(432) + N'a c'
        + NCHAR(7853) + N'p nh' + NCHAR(7853) + N't';

UPDATE dbo.san_pham
SET chat_lieu = @default_material
WHERE chat_lieu IS NULL
   OR LTRIM(RTRIM(chat_lieu)) = N''
   OR CONVERT(VARBINARY(MAX), chat_lieu) = 0x43006800C600B000610020006300E100BA00AD00700020006E006800E100BA00AD007400;
