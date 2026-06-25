package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class HoaDonDetailDTO {
    private Integer idHoaDon;
    private String tenKhachHang;
    private String emailKhachHang;
    private BigDecimal tongTien;
    private String trangThaiDon;
    private String ngayTaoFormatted;

    // Danh sách sản phẩm trong hóa đơn
    private List<SanPhamChiTietDTO> danhSachSanPham;

    // Lịch sử thay đổi trạng thái
    private List<LichSuDTO> lichSuCapNhat;

    @Data
    public static class SanPhamChiTietDTO {
        private String tenSanPham;
        private String mauSac;
        private String kichThuoc;
        private Integer soLuong;
        private BigDecimal giaThoiDiemMua;
        private BigDecimal thanhTien;
    }

    @Data
    public static class LichSuDTO {
        private String trangThai;
        private String ngayCapNhatFormatted;
    }
}