/* Chuyển chất liệu từ chữ tự do sang danh mục quản lý riêng. */

IF OBJECT_ID(N'dbo.chat_lieu', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.chat_lieu (
        id_chat_lieu INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        ten_chat_lieu NVARCHAR(150) NOT NULL,
        trang_thai BIT NOT NULL CONSTRAINT DF_chat_lieu_trang_thai DEFAULT 1,
        CONSTRAINT UQ_chat_lieu_ten UNIQUE (ten_chat_lieu)
    );
END;
GO

/* Chỉ dùng cột tạm ở sản phẩm khi hệ thống chưa chuyển sang chất liệu theo biến thể. */
IF COL_LENGTH(N'dbo.san_pham_chi_tiet', N'id_chat_lieu') IS NULL
   AND COL_LENGTH(N'dbo.san_pham', N'id_chat_lieu') IS NULL
BEGIN
    ALTER TABLE dbo.san_pham ADD id_chat_lieu INT NULL;
END;
GO

IF COL_LENGTH(N'dbo.san_pham_chi_tiet', N'id_chat_lieu') IS NULL
   AND COL_LENGTH(N'dbo.san_pham', N'id_chat_lieu') IS NOT NULL
   AND NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_san_pham_chat_lieu')
BEGIN
    ALTER TABLE dbo.san_pham
        ADD CONSTRAINT FK_san_pham_chat_lieu
        FOREIGN KEY (id_chat_lieu) REFERENCES dbo.chat_lieu(id_chat_lieu);
END;
GO

/* Giữ nguyên chất liệu hiện có bằng cách tạo danh mục từ dữ liệu cũ. */
IF COL_LENGTH(N'dbo.san_pham_chi_tiet', N'id_chat_lieu') IS NULL
   AND COL_LENGTH(N'dbo.san_pham', N'chat_lieu') IS NOT NULL
   AND COL_LENGTH(N'dbo.san_pham', N'id_chat_lieu') IS NOT NULL
BEGIN
    EXEC(N'
        INSERT INTO dbo.chat_lieu (ten_chat_lieu, trang_thai)
        SELECT DISTINCT LTRIM(RTRIM(sp.chat_lieu)), CAST(1 AS BIT)
        FROM dbo.san_pham sp
        WHERE sp.chat_lieu IS NOT NULL
          AND LTRIM(RTRIM(sp.chat_lieu)) <> N''''
          AND NOT EXISTS (
              SELECT 1
              FROM dbo.chat_lieu cl
              WHERE LOWER(cl.ten_chat_lieu) = LOWER(LTRIM(RTRIM(sp.chat_lieu)))
          );

        UPDATE sp
        SET id_chat_lieu = cl.id_chat_lieu
        FROM dbo.san_pham sp
        INNER JOIN dbo.chat_lieu cl
            ON LOWER(cl.ten_chat_lieu) = LOWER(LTRIM(RTRIM(sp.chat_lieu)))
        WHERE sp.id_chat_lieu IS NULL;');
END;
GO
