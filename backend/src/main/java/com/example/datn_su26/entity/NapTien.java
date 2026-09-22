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
@Table(name = "nap_tien")
public class NapTien {

    public static final String PENDING = "CHO_THANH_TOAN";
    public static final String COMPLETED = "HOAN_THANH";
    public static final String CANCELLED = "HUY";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nap_tien")
    private Integer id;

    @Column(name = "ma_don", nullable = false, unique = true, length = 20)
    private String maDon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "so_tien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien = BigDecimal.ZERO;

    @Column(name = "cong_thanh_toan", nullable = false, length = 150)
    private String congThanhToan = "NGAN HANG MB BANK";

    @Column(name = "trang_thai", nullable = false, length = 30)
    private String trangThai = PENDING;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao = LocalDateTime.now();

    public Integer getId() {
        return id;
    }

    public String getMaDon() {
        return maDon;
    }

    public void setMaDon(String maDon) {
        this.maDon = maDon;
    }

    public NguoiDung getNguoiDung() {
        return nguoiDung;
    }

    public void setNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public BigDecimal getSoTien() {
        return soTien == null ? BigDecimal.ZERO : soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien == null ? BigDecimal.ZERO : soTien;
    }

    public String getCongThanhToan() {
        return congThanhToan;
    }

    public void setCongThanhToan(String congThanhToan) {
        this.congThanhToan = congThanhToan;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getTrangThaiHienThi() {
        if (COMPLETED.equals(trangThai)) {
            return "Đã thanh toán";
        }
        if (CANCELLED.equals(trangThai)) {
            return "Đã hủy";
        }
        return "Chưa thanh toán";
    }

    public String getTrangThaiDonHienThi() {
        if (COMPLETED.equals(trangThai)) {
            return "Hoàn thành";
        }
        if (CANCELLED.equals(trangThai)) {
            return "Đã hủy";
        }
        return "Chờ";
    }
}
