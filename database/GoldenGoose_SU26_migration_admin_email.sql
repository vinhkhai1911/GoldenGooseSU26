-- Đổi email đăng nhập mặc định của tài khoản Admin.
-- Chạy an toàn: chỉ thay đổi khi email mới chưa thuộc về tài khoản khác.
SET XACT_ABORT ON;
BEGIN TRANSACTION;

IF NOT EXISTS (
    SELECT 1
    FROM dbo.nguoi_dung
    WHERE LOWER(email) = 'admin@goldgoose.com'
)
BEGIN
    UPDATE dbo.nguoi_dung
    SET email = 'admin@goldgoose.com'
    WHERE LOWER(email) = 'admin@goldengoose.com';
END;

UPDATE dbo.nguoi_dung
SET ho_ten = N'Admin Gold Goose'
WHERE LOWER(email) = 'admin@goldgoose.com';

COMMIT TRANSACTION;
