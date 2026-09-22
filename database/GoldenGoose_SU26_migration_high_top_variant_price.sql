/* High-top style id = 2; low-top style id = 1. */
UPDATE cao
SET cao.gia_ban = thap.gia_ban + 500000
FROM dbo.san_pham_chi_tiet AS cao
JOIN dbo.san_pham_chi_tiet AS thap
    ON thap.id_san_pham = cao.id_san_pham
    AND thap.id_kich_thuoc = cao.id_kich_thuoc
    AND thap.id_mau_sac = cao.id_mau_sac
WHERE cao.id_kieu_dang = 2
  AND thap.id_kieu_dang = 1
  AND cao.gia_ban <> thap.gia_ban + 500000;
GO
