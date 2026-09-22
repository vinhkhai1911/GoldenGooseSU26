/* Tài khoản khách do admin tạo cần tự đặt mật khẩu ở lần đăng nhập đầu tiên. */
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;

IF COL_LENGTH('dbo.nguoi_dung', 'yeu_cau_dat_mat_khau') IS NULL
BEGIN
    ALTER TABLE dbo.nguoi_dung
        ADD yeu_cau_dat_mat_khau BIT NOT NULL
            CONSTRAINT DF_nguoi_dung_yeu_cau_dat_mat_khau DEFAULT (0);
END
