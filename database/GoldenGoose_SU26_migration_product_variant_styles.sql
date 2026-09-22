-- Tạo biến thể còn thiếu cho từng kiểu dáng đã gắn với sản phẩm.
-- Mỗi kiểu dáng nhận cùng size, màu, giá, số lượng và trạng thái từ biến thể hiện có.

INSERT INTO dbo.san_pham_chi_tiet (
    id_san_pham, id_kich_thuoc, id_mau_sac, id_kieu_dang, so_luong, gia_ban, trang_thai
)
SELECT
    source.id_san_pham,
    source.id_kich_thuoc,
    source.id_mau_sac,
    product_style.id_kieu_dang,
    source.so_luong,
    source.gia_ban,
    source.trang_thai
FROM dbo.san_pham_chi_tiet AS source
JOIN dbo.san_pham_kieu_dang AS product_style
    ON product_style.id_san_pham = source.id_san_pham
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.san_pham_chi_tiet AS target
    WHERE target.id_san_pham = source.id_san_pham
      AND target.id_kich_thuoc = source.id_kich_thuoc
      AND target.id_mau_sac = source.id_mau_sac
      AND target.id_kieu_dang = product_style.id_kieu_dang
);
GO
