package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "voucher_van_chuyen")
public class VoucherVanChuyen {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_voucher_van_chuyen") private Integer id;
    @Column(name = "ma_code", nullable = false, unique = true, length = 50) private String maCode;
    @Column(name = "gia_tri_giam", nullable = false, precision = 18, scale = 2) private BigDecimal giaTriGiam;
    @Column(name = "gia_tri_don_toi_thieu", precision = 18, scale = 2) private BigDecimal giaTriDonToiThieu = BigDecimal.ZERO;
    @Column(name = "ngay_bat_dau") private LocalDateTime ngayBatDau;
    @Column(name = "ngay_ket_thuc") private LocalDateTime ngayKetThuc;
    @Column(name = "trang_thai", nullable = false) private Boolean trangThai = true;
    public Integer getId() { return id; }
    public String getMaCode() { return maCode; }
    public void setMaCode(String maCode) { this.maCode = maCode; }
    public BigDecimal getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(BigDecimal giaTriGiam) { this.giaTriGiam = giaTriGiam; }
    public BigDecimal getGiaTriDonToiThieu() { return giaTriDonToiThieu; }
    public void setGiaTriDonToiThieu(BigDecimal giaTriDonToiThieu) { this.giaTriDonToiThieu = giaTriDonToiThieu; }
    public LocalDateTime getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDateTime ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDateTime getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDateTime ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
    public boolean isUsableFor(BigDecimal orderAmount, LocalDateTime now) {
        return Boolean.TRUE.equals(trangThai) && (ngayBatDau == null || !ngayBatDau.isAfter(now))
                && (ngayKetThuc == null || !ngayKetThuc.isBefore(now))
                && (giaTriDonToiThieu == null || orderAmount.compareTo(giaTriDonToiThieu) >= 0);
    }
}
