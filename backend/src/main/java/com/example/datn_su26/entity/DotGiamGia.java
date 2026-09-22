package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "dot_giam_gia")
public class DotGiamGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dot_giam_gia")
    private Integer id;

    @Column(name = "ma_dot", unique = true, length = 50)
    private String maDot;

    @Column(name = "ten_dot", length = 150)
    private String tenDot;

    @Column(name = "kieu_giam_gia", length = 20)
    private String kieuGiamGia;

    @Column(name = "gia_tri_giam", precision = 18, scale = 2)
    private BigDecimal giaTriGiam;

    @Column(name = "ngay_bat_dau")
    private LocalDateTime ngayBatDau;

    @Column(name = "ngay_ket_thuc")
    private LocalDateTime ngayKetThuc;

    @Column(name = "trang_thai")
    private Boolean trangThai = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "giam_gia_san_pham",
            joinColumns = @JoinColumn(name = "id_dot_giam_gia"),
            inverseJoinColumns = @JoinColumn(name = "id_san_pham"))
    private Set<SanPham> sanPhams = new LinkedHashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "dot_giam_gia_san_pham_chi_tiet",
            joinColumns = @JoinColumn(name = "id_dot_giam_gia"),
            inverseJoinColumns = @JoinColumn(name = "id_spct"))
    private Set<SanPhamChiTiet> sanPhamChiTiets = new LinkedHashSet<>();

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getMaDot() { return maDot; }
    public void setMaDot(String maDot) { this.maDot = maDot; }
    public String getTenDot() { return tenDot; }
    public void setTenDot(String tenDot) { this.tenDot = tenDot; }
    public String getKieuGiamGia() { return kieuGiamGia; }
    public void setKieuGiamGia(String kieuGiamGia) { this.kieuGiamGia = kieuGiamGia; }
    public BigDecimal getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(BigDecimal giaTriGiam) { this.giaTriGiam = giaTriGiam; }
    public LocalDateTime getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDateTime ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDateTime getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDateTime ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
    public Set<SanPham> getSanPhams() { return sanPhams; }
    public void setSanPhams(Set<SanPham> sanPhams) {
        this.sanPhams = sanPhams == null ? new LinkedHashSet<>() : new LinkedHashSet<>(sanPhams);
    }
    public Set<SanPhamChiTiet> getSanPhamChiTiets() { return sanPhamChiTiets; }
    public void setSanPhamChiTiets(Set<SanPhamChiTiet> sanPhamChiTiets) {
        this.sanPhamChiTiets = sanPhamChiTiets == null ? new LinkedHashSet<>() : new LinkedHashSet<>(sanPhamChiTiets);
    }

    public boolean isDangHoatDong() { return Boolean.TRUE.equals(trangThai); }
    public boolean isChuaBatDau() { return ngayBatDau != null && ngayBatDau.isAfter(LocalDateTime.now()); }
    public boolean isHetHan() { return ngayKetThuc != null && !ngayKetThuc.isAfter(LocalDateTime.now()); }
    public String getTrangThaiHienThi() {
        if (!isDangHoatDong()) return "Bị vô hiệu hóa";
        if (isHetHan()) return "Đã kết thúc";
        if (isChuaBatDau()) return "Sắp diễn ra";
        return "Đang diễn ra";
    }
    public String getGiaTriHienThi() {
        if (giaTriGiam == null) return "";
        return "PERCENT".equalsIgnoreCase(kieuGiamGia)
                ? giaTriGiam.stripTrailingZeros().toPlainString() + "%"
                : giaTriGiam.toBigInteger() + " đ";
    }
}
