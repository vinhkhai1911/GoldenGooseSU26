package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.example.datn_su26.util.HoaDonTypeOptions;
import com.example.datn_su26.util.ThanhToanOptions;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hoa_don")
public class HoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hoa_don")
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_nguoi_dung")
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_ma_giam_gia")
    private MaGiamGia maGiamGia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_xa_giao_hang")
    private Xa xaGiaoHang;

    @Column(name = "dia_chi_giao_hang", length = 255)
    private String diaChiGiaoHang;

    @Column(name = "ten_khach_le", length = 150)
    private String tenKhachLe;

    @Column(name = "email_khach_le", length = 150)
    private String emailKhachLe;

    @Column(name = "sdt_khach_le", length = 20)
    private String sdtKhachLe;

    @Column(name = "client_key_khach_le", length = 64)
    private String clientKeyKhachLe;

    @Column(name = "phi_van_chuyen", precision = 18, scale = 2)
    private BigDecimal phiVanChuyen = BigDecimal.ZERO;

    @Column(name = "tong_tien", precision = 18, scale = 2)
    private BigDecimal tongTien = BigDecimal.ZERO;

    @Column(name = "trang_thai_don", length = 30)
    private String trangThaiDon = "CHO_XAC_NHAN";

    @Column(name = "phuong_thuc_thanh_toan", length = 30)
    private String phuongThucThanhToan = ThanhToanOptions.CASH;

    @Column(name = "trang_thai_thanh_toan", length = 30)
    private String trangThaiThanhToan = ThanhToanOptions.UNPAID;

    @Column(name = "ma_thanh_toan", length = 80)
    private String maThanhToan;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public NguoiDung getNguoiDung() {
        return nguoiDung;
    }

    public void setNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public MaGiamGia getMaGiamGia() {
        return maGiamGia;
    }

    public void setMaGiamGia(MaGiamGia maGiamGia) {
        this.maGiamGia = maGiamGia;
    }

    public Xa getXaGiaoHang() {
        return xaGiaoHang;
    }

    public void setXaGiaoHang(Xa xaGiaoHang) {
        this.xaGiaoHang = xaGiaoHang;
    }

    public String getDiaChiGiaoHang() {
        return diaChiGiaoHang;
    }

    public void setDiaChiGiaoHang(String diaChiGiaoHang) {
        this.diaChiGiaoHang = diaChiGiaoHang;
    }

    public String getTenKhachLe() {
        return tenKhachLe;
    }

    public void setTenKhachLe(String tenKhachLe) {
        this.tenKhachLe = tenKhachLe;
    }

    public String getEmailKhachLe() {
        return emailKhachLe;
    }

    public void setEmailKhachLe(String emailKhachLe) {
        this.emailKhachLe = emailKhachLe;
    }

    public String getSdtKhachLe() {
        return sdtKhachLe;
    }

    public void setSdtKhachLe(String sdtKhachLe) {
        this.sdtKhachLe = sdtKhachLe;
    }

    public String getClientKeyKhachLe() {
        return clientKeyKhachLe;
    }

    public void setClientKeyKhachLe(String clientKeyKhachLe) {
        this.clientKeyKhachLe = clientKeyKhachLe;
    }

    public BigDecimal getPhiVanChuyen() {
        return phiVanChuyen;
    }

    public void setPhiVanChuyen(BigDecimal phiVanChuyen) {
        this.phiVanChuyen = phiVanChuyen;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public String getTrangThaiDon() {
        return trangThaiDon;
    }

    public void setTrangThaiDon(String trangThaiDon) {
        this.trangThaiDon = trangThaiDon;
    }

    public String getPhuongThucThanhToan() {
        return phuongThucThanhToan;
    }

    public void setPhuongThucThanhToan(String phuongThucThanhToan) {
        this.phuongThucThanhToan = phuongThucThanhToan;
    }

    public String getTrangThaiThanhToan() {
        return trangThaiThanhToan;
    }

    public void setTrangThaiThanhToan(String trangThaiThanhToan) {
        this.trangThaiThanhToan = trangThaiThanhToan;
    }

    public String getMaThanhToan() {
        return maThanhToan;
    }

    public void setMaThanhToan(String maThanhToan) {
        this.maThanhToan = maThanhToan;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public boolean isChoXacNhan() {
        return "CHO_XAC_NHAN".equals(trangThaiDon);
    }

    public String getDiaChiGiaoHangDayDu() {
        if (xaGiaoHang == null) {
            return diaChiGiaoHang;
        }

        StringBuilder address = new StringBuilder();
        appendAddressPart(address, diaChiGiaoHang);
        appendAddressPart(address, xaGiaoHang.getTenXa());
        Huyen huyen = xaGiaoHang.getHuyen();
        if (huyen != null) {
            appendAddressPart(address, huyen.getTenHuyen());
            if (huyen.getTinh() != null) {
                appendAddressPart(address, huyen.getTinh().getTenTinh());
            }
        }
        return address.toString();
    }

    public String getTrangThaiHienThi() {
        return switch (trangThaiDon == null ? "" : trangThaiDon) {
            case "CHO_XAC_NHAN" -> "Chờ xác nhận";
            case "DA_XAC_NHAN" -> "Đã xác nhận";
            case "DANG_GIAO" -> "Đang giao";
            case "HOAN_THANH" -> "Hoàn thành";
            case "HUY" -> "Hủy";
            case "HOAN_TRA" -> "Hoàn trả";
            default -> "Không xác định";
        };
    }

    public String getTenNguoiNhanHienThi() {
        if (nguoiDung != null && nguoiDung.getHoTen() != null && !nguoiDung.getHoTen().isBlank()) {
            return nguoiDung.getHoTen();
        }
        return tenKhachLe;
    }

    public String getEmailNguoiNhanHienThi() {
        if (nguoiDung != null && nguoiDung.getEmail() != null && !nguoiDung.getEmail().isBlank()) {
            return nguoiDung.getEmail();
        }
        return emailKhachLe;
    }

    public boolean isKhachLeOnline() {
        return nguoiDung == null && clientKeyKhachLe != null && !clientKeyKhachLe.isBlank();
    }

    public boolean isMuaOnline() {
        return isKhachLeOnline()
                || xaGiaoHang != null
                || (diaChiGiaoHang != null && !diaChiGiaoHang.isBlank());
    }

    public String getLoaiHoaDon() {
        return HoaDonTypeOptions.getType(isMuaOnline());
    }

    public String getLoaiHoaDonHienThi() {
        return HoaDonTypeOptions.getLabel(isMuaOnline());
    }

    public String getPhuongThucThanhToanHienThi() {
        return isMuaOnline()
                ? ThanhToanOptions.getOnlineMethodLabel(phuongThucThanhToan)
                : ThanhToanOptions.getMethodLabel(phuongThucThanhToan);
    }

    public String getTrangThaiThanhToanHienThi() {
        return ThanhToanOptions.getStatusLabel(trangThaiThanhToan);
    }

    public boolean isThanhToanOnline() {
        return ThanhToanOptions.isOnlineMethod(phuongThucThanhToan);
    }

    private void appendAddressPart(StringBuilder address, String part) {
        if (part == null || part.isBlank()) {
            return;
        }
        if (address.length() > 0) {
            address.append(", ");
        }
        address.append(part.trim());
    }
}
