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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rut_tien")
public class RutTien {
    public static final String PENDING = "CHO_DUYET";
    public static final String TRANSFERRED = "DA_CHUYEN";
    public static final String REJECTED = "TU_CHOI";
    public static final String CANCELLED = "DA_HUY";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rut_tien") private Integer id;
    @Column(name = "ma_yeu_cau", nullable = false, unique = true, length = 30) private String maYeuCau;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "id_nguoi_dung", nullable = false) private NguoiDung nguoiDung;
    @Column(name = "so_tien", nullable = false, precision = 18, scale = 2) private BigDecimal soTien = BigDecimal.ZERO;
    @Column(name = "ten_ngan_hang", nullable = false, length = 150) private String tenNganHang;
    @Column(name = "so_tai_khoan", nullable = false, length = 50) private String soTaiKhoan;
    @Column(name = "chu_tai_khoan", nullable = false, length = 150) private String chuTaiKhoan;
    @Column(name = "trang_thai", nullable = false, length = 30) private String trangThai = PENDING;
    @Column(name = "ly_do_tu_choi", length = 500) private String lyDoTuChoi;
    @Column(name = "ngay_tao") private LocalDateTime ngayTao = LocalDateTime.now();
    @Column(name = "ngay_xu_ly") private LocalDateTime ngayXuLy;

    public Integer getId() { return id; }
    public String getMaYeuCau() { return maYeuCau; }
    public void setMaYeuCau(String maYeuCau) { this.maYeuCau = maYeuCau; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public BigDecimal getSoTien() { return soTien == null ? BigDecimal.ZERO : soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien == null ? BigDecimal.ZERO : soTien; }
    public String getTenNganHang() { return tenNganHang; }
    public void setTenNganHang(String tenNganHang) { this.tenNganHang = tenNganHang; }
    public String getSoTaiKhoan() { return soTaiKhoan; }
    public void setSoTaiKhoan(String soTaiKhoan) { this.soTaiKhoan = soTaiKhoan; }
    public String getChuTaiKhoan() { return chuTaiKhoan; }
    public void setChuTaiKhoan(String chuTaiKhoan) { this.chuTaiKhoan = chuTaiKhoan; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
    public LocalDateTime getNgayXuLy() { return ngayXuLy; }
    public void setNgayXuLy(LocalDateTime ngayXuLy) { this.ngayXuLy = ngayXuLy; }
    public String getTrangThaiHienThi() {
        return switch (trangThai == null ? "" : trangThai) {
            case TRANSFERRED -> "Đã chuyển tiền";
            case REJECTED -> "Đã từ chối";
            case CANCELLED -> "Đã hủy";
            default -> "Chờ duyệt";
        };
    }
}
