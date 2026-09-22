/*
   Move material from product level to product-variant level.
   Existing material values are copied to every variant before the old column is removed.
*/
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

IF OBJECT_ID(N'dbo.san_pham_chi_tiet', N'U') IS NOT NULL
BEGIN
    IF COL_LENGTH(N'dbo.san_pham_chi_tiet', N'id_chat_lieu') IS NULL
    BEGIN
        ALTER TABLE dbo.san_pham_chi_tiet ADD id_chat_lieu INT NULL;
    END;

    IF COL_LENGTH(N'dbo.san_pham', N'id_chat_lieu') IS NOT NULL
    BEGIN
        EXEC(N'
            UPDATE chi_tiet
            SET chi_tiet.id_chat_lieu = san_pham.id_chat_lieu
            FROM dbo.san_pham_chi_tiet AS chi_tiet
            INNER JOIN dbo.san_pham AS san_pham ON san_pham.id_san_pham = chi_tiet.id_san_pham
            WHERE chi_tiet.id_chat_lieu IS NULL
              AND san_pham.id_chat_lieu IS NOT NULL;');
    END;

    IF NOT EXISTS (
        SELECT 1
        FROM sys.foreign_keys
        WHERE name = N'FK_san_pham_chi_tiet_chat_lieu'
          AND parent_object_id = OBJECT_ID(N'dbo.san_pham_chi_tiet'))
    BEGIN
        ALTER TABLE dbo.san_pham_chi_tiet
            ADD CONSTRAINT FK_san_pham_chi_tiet_chat_lieu
            FOREIGN KEY (id_chat_lieu) REFERENCES dbo.chat_lieu(id_chat_lieu);
    END;
END;
GO

IF COL_LENGTH(N'dbo.san_pham', N'id_chat_lieu') IS NOT NULL
BEGIN
    DECLARE @productMaterialForeignKey SYSNAME;
    SELECT TOP (1) @productMaterialForeignKey = fk.name
    FROM sys.foreign_keys AS fk
    INNER JOIN sys.foreign_key_columns AS fkc ON fkc.constraint_object_id = fk.object_id
    WHERE fk.parent_object_id = OBJECT_ID(N'dbo.san_pham')
      AND COL_NAME(fkc.parent_object_id, fkc.parent_column_id) = N'id_chat_lieu';

    IF @productMaterialForeignKey IS NOT NULL
    BEGIN
        DECLARE @dropProductMaterialForeignKeySql NVARCHAR(MAX) =
            N'ALTER TABLE dbo.san_pham DROP CONSTRAINT ' + QUOTENAME(@productMaterialForeignKey);
        EXEC sp_executesql @dropProductMaterialForeignKeySql;
    END;

    ALTER TABLE dbo.san_pham DROP COLUMN id_chat_lieu;
END;
GO
