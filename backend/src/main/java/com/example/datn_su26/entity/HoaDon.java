package com.example.datn_su26.entity;

import com.example.datn_su26.util.HoaDonTypeOptions;
import com.example.datn_su26.util.ThanhToanOptions;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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

    @Column(name = "sdt_nguoi_nhan", length = 20)
    private String sdtNguoiNhan;

    @Column(name = "client_key_khach_le", length = 64)
    private String clientKeyKhachLe;

    @Column(name = "kenh_ban", length = 20)
    private String kenhBan;

    @Column(name = "phi_van_chuyen", precision = 18, scale = 2)
    private BigDecimal phiVanChuyen = BigDecimal.ZERO;

    @Column(name = "phi_van_chuyen_goc", precision = 18, scale = 2)
    private BigDecimal phiVanChuyenGoc = BigDecimal.ZERO;

    @Column(name = "giam_phi_van_chuyen", precision = 18, scale = 2)
    private BigDecimal giamPhiVanChuyen = BigDecimal.ZERO;

    @Column(name = "phuong_thuc_van_chuyen", length = 30)
    private String phuongThucVanChuyen = "TIEU_CHUAN";

    @Column(name = "don_vi_van_chuyen", length = 100)
    private String donViVanChuyen = "Gold Goose Delivery";

    @Column(name = "ma_van_don", length = 80)
    private String maVanDon;

    @Column(name = "ngay_giao_du_kien")
    private LocalDateTime ngayGiaoDuKien;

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

    /** True khi hệ thống được phép tự áp dụng mã giảm giá hóa đơn tốt nhất tại quầy. */
    @Column(name = "tu_dong_chon_ma_giam_gia")
    private Boolean tuDongChonMaGiamGia = true;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public MaGiamGia getMaGiamGia() { return maGiamGia; }
    public void setMaGiamGia(MaGiamGia maGiamGia) { this.maGiamGia = maGiamGia; }
    public Xa getXaGiaoHang() { return xaGiaoHang; }
    public void setXaGiaoHang(Xa xaGiaoHang) { this.xaGiaoHang = xaGiaoHang; }
    public String getDiaChiGiaoHang() { return diaChiGiaoHang; }
    public void setDiaChiGiaoHang(String diaChiGiaoHang) { this.diaChiGiaoHang = diaChiGiaoHang; }
    public String getTenKhachLe() { return tenKhachLe; }
    public void setTenKhachLe(String tenKhachLe) { this.tenKhachLe = tenKhachLe; }
    public String getEmailKhachLe() { return emailKhachLe; }
    public void setEmailKhachLe(String emailKhachLe) { this.emailKhachLe = emailKhachLe; }
    public String getSdtKhachLe() { return sdtKhachLe; }
    public void setSdtKhachLe(String sdtKhachLe) { this.sdtKhachLe = sdtKhachLe; }
    public String getSdtNguoiNhan() { return sdtNguoiNhan; }
    public void setSdtNguoiNhan(String sdtNguoiNhan) { this.sdtNguoiNhan = sdtNguoiNhan; }
    public String getClientKeyKhachLe() { return clientKeyKhachLe; }
    public void setClientKeyKhachLe(String clientKeyKhachLe) { this.clientKeyKhachLe = clientKeyKhachLe; }
    public String getKenhBan() { return kenhBan; }
    public void setKenhBan(String kenhBan) { this.kenhBan = kenhBan; }
    public BigDecimal getPhiVanChuyen() { return phiVanChuyen; }
    public void setPhiVanChuyen(BigDecimal phiVanChuyen) { this.phiVanChuyen = phiVanChuyen; }
    public BigDecimal getPhiVanChuyenGoc() { return phiVanChuyenGoc; }
    public void setPhiVanChuyenGoc(BigDecimal phiVanChuyenGoc) { this.phiVanChuyenGoc = phiVanChuyenGoc; }
    public BigDecimal getGiamPhiVanChuyen() { return giamPhiVanChuyen; }
    public void setGiamPhiVanChuyen(BigDecimal giamPhiVanChuyen) { this.giamPhiVanChuyen = giamPhiVanChuyen; }
    public String getPhuongThucVanChuyen() { return phuongThucVanChuyen; }
    public void setPhuongThucVanChuyen(String phuongThucVanChuyen) { this.phuongThucVanChuyen = phuongThucVanChuyen; }
    public String getDonViVanChuyen() { return donViVanChuyen; }
    public void setDonViVanChuyen(String donViVanChuyen) { this.donViVanChuyen = donViVanChuyen; }
    public String getMaVanDon() { return maVanDon; }
    public void setMaVanDon(String maVanDon) { this.maVanDon = maVanDon; }
    public LocalDateTime getNgayGiaoDuKien() { return ngayGiaoDuKien; }
    public void setNgayGiaoDuKien(LocalDateTime ngayGiaoDuKien) { this.ngayGiaoDuKien = ngayGiaoDuKien; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public String getTrangThaiDon() { return trangThaiDon; }
    public void setTrangThaiDon(String trangThaiDon) { this.trangThaiDon = trangThaiDon; }
    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
    public void setPhuongThucThanhToan(String phuongThucThanhToan) { this.phuongThucThanhToan = phuongThucThanhToan; }
    public String getTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) { this.trangThaiThanhToan = trangThaiThanhToan; }
    public String getMaThanhToan() { return maThanhToan; }
    public void setMaThanhToan(String maThanhToan) { this.maThanhToan = maThanhToan; }
    public boolean isTuDongChonMaGiamGia() { return !Boolean.FALSE.equals(tuDongChonMaGiamGia); }
    public void setTuDongChonMaGiamGia(Boolean tuDongChonMaGiamGia) { this.tuDongChonMaGiamGia = tuDongChonMaGiamGia; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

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
        if (isTaiQuayDaThanhToan()) {
            return "Đã thanh toán";
        }
        return switch (trangThaiDon == null ? "" : trangThaiDon) {
            case "CHO_XAC_NHAN" -> "Chờ xác nhận";
            case "DA_XAC_NHAN" -> "Đã xác nhận";
            case "DANG_GIAO" -> "Đang giao";
            case "HOAN_THANH" -> "Đã nhận hàng";
            case "HUY" -> "Đã hủy";
            case "HOAN_TRA" -> "Trả hàng";
            case "DA_HOAN_TIEN" -> "Đã hoàn tiền";
            default -> "Không xác định";
        };
    }
    public String getTenNguoiNhanHienThi() {
        if (tenKhachLe != null && !tenKhachLe.isBlank()) {
            return tenKhachLe;
        }
        if (nguoiDung != null && nguoiDung.getHoTen() != null && !nguoiDung.getHoTen().isBlank()) {
            return nguoiDung.getHoTen();
        }
        return null;
    }

    public String getEmailNguoiNhanHienThi() {
        if (emailKhachLe != null && !emailKhachLe.isBlank()) {
            return emailKhachLe;
        }
        if (nguoiDung != null && nguoiDung.getEmail() != null && !nguoiDung.getEmail().isBlank()) {
            return nguoiDung.getEmail();
        }
        return null;
    }

    public String getSdtNguoiNhanHienThi() {
        if (sdtNguoiNhan != null && !sdtNguoiNhan.isBlank()) {
            return sdtNguoiNhan;
        }
        if (nguoiDung != null && nguoiDung.getSoDienThoai() != null && !nguoiDung.getSoDienThoai().isBlank()) {
            return nguoiDung.getSoDienThoai();
        }
        return sdtKhachLe;
    }

    public boolean isKhachLeOnline() {
        return nguoiDung == null && clientKeyKhachLe != null && !clientKeyKhachLe.isBlank();
    }

    /**
     * Guest online orders are the only invoices for which staff can create a
     * return request from the invoice list. Account customers use their own
     * return-request flow instead.
     */
    public boolean isKhachLeMuaOnline() {
        return isMuaOnline() && nguoiDung == null;
    }

    /**
     * Invoice slot created by the counter screen before a staff member adds any item or customer.
     * It is an in-progress workspace, not an actual guest customer's invoice.
     */
    public boolean isHoaDonNhapTaiQuayRong() {
        return !isMuaOnline()
                && nguoiDung == null
                && (tongTien == null || tongTien.signum() == 0)
                && (tenKhachLe == null || tenKhachLe.isBlank())
                && (sdtKhachLe == null || sdtKhachLe.isBlank());
    }

    public boolean isMuaOnline() {
        if (kenhBan != null && !kenhBan.isBlank()) {
            return "ONLINE".equalsIgnoreCase(kenhBan);
        }
        return isKhachLeOnline()
                || xaGiaoHang != null
                || (diaChiGiaoHang != null && !diaChiGiaoHang.isBlank());
    }

    public boolean isTaiQuayDaThanhToan() {
        return !isMuaOnline() && ThanhToanOptions.PAID.equals(trangThaiThanhToan);
    }

    public String getLoaiHoaDon() {
        return HoaDonTypeOptions.getType(isMuaOnline());
    }

    public String getLoaiHoaDonHienThi() {
        String loaiKhachHang = nguoiDung == null ? "Khách lẻ" : "Khách có tài khoản";
        return HoaDonTypeOptions.getLabel(isMuaOnline()) + " - " + loaiKhachHang;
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

