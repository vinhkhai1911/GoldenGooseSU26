/*
  Chạy một lần trên SQL Server cho database GoldenGooseSU26 hiện có.
  Đổi tên vật lý theo nghiệp vụ Hãng, giữ nguyên dữ liệu và khóa ngoại.
*/

SET XACT_ABORT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    IF OBJECT_ID(N'dbo.danh_muc', N'U') IS NOT NULL
       AND OBJECT_ID(N'dbo.hang', N'U') IS NOT NULL
    BEGIN
        THROW 50001, N'Không thể đổi tên: cả danh_muc và hang đang tồn tại.', 1;
    END;

    IF OBJECT_ID(N'dbo.danh_muc', N'U') IS NOT NULL
        EXEC sp_rename N'dbo.danh_muc', N'hang';

    IF COL_LENGTH(N'dbo.hang', N'id_danh_muc') IS NOT NULL
        EXEC sp_rename N'dbo.hang.id_danh_muc', N'id_hang', N'COLUMN';

    IF COL_LENGTH(N'dbo.hang', N'ten_danh_muc') IS NOT NULL
        EXEC sp_rename N'dbo.hang.ten_danh_muc', N'ten_hang', N'COLUMN';

    IF COL_LENGTH(N'dbo.san_pham', N'id_danh_muc') IS NOT NULL
        EXEC sp_rename N'dbo.san_pham.id_danh_muc', N'id_hang', N'COLUMN';

    IF OBJECT_ID(N'dbo.san_pham_danh_muc', N'U') IS NOT NULL
       AND OBJECT_ID(N'dbo.san_pham_hang', N'U') IS NOT NULL
    BEGIN
        THROW 50002, N'Không thể đổi tên: cả san_pham_danh_muc và san_pham_hang đang tồn tại.', 1;
    END;

    IF OBJECT_ID(N'dbo.san_pham_danh_muc', N'U') IS NOT NULL
        EXEC sp_rename N'dbo.san_pham_danh_muc', N'san_pham_hang';

    IF COL_LENGTH(N'dbo.san_pham_hang', N'id_danh_muc') IS NOT NULL
        EXEC sp_rename N'dbo.san_pham_hang.id_danh_muc', N'id_hang', N'COLUMN';

    IF OBJECT_ID(N'dbo.lich_su_xoa_danh_muc', N'U') IS NOT NULL
       AND OBJECT_ID(N'dbo.lich_su_xoa_hang', N'U') IS NOT NULL
    BEGIN
        THROW 50003, N'Không thể đổi tên: cả hai bảng lịch sử hãng đang tồn tại.', 1;
    END;

    IF OBJECT_ID(N'dbo.lich_su_xoa_danh_muc', N'U') IS NOT NULL
        EXEC sp_rename N'dbo.lich_su_xoa_danh_muc', N'lich_su_xoa_hang';

    IF COL_LENGTH(N'dbo.lich_su_xoa_hang', N'id_lich_su_xoa_danh_muc') IS NOT NULL
        EXEC sp_rename N'dbo.lich_su_xoa_hang.id_lich_su_xoa_danh_muc', N'id_lich_su_xoa_hang', N'COLUMN';

    IF COL_LENGTH(N'dbo.lich_su_xoa_hang', N'id_danh_muc_cu') IS NOT NULL
        EXEC sp_rename N'dbo.lich_su_xoa_hang.id_danh_muc_cu', N'id_hang_cu', N'COLUMN';

    IF COL_LENGTH(N'dbo.lich_su_xoa_hang', N'ten_danh_muc') IS NOT NULL
        EXEC sp_rename N'dbo.lich_su_xoa_hang.ten_danh_muc', N'ten_hang', N'COLUMN';

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
