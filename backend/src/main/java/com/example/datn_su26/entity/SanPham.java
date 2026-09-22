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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "san_pham")
public class SanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_san_pham")
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_hang")
    private DanhMuc danhMuc;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_kieu_dang")
    private KieuDang kieuDang;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "san_pham_kieu_dang",
            joinColumns = @JoinColumn(name = "id_san_pham"),
            inverseJoinColumns = @JoinColumn(name = "id_kieu_dang"))
    private Set<KieuDang> kieuDangs = new LinkedHashSet<>();

    @Column(name = "ten_san_pham", nullable = false, length = 200)
    private String tenSanPham;

    @Column(name = "gia_goc", precision = 18, scale = 2)
    private BigDecimal giaGoc;

    @Column(name = "trang_thai")
    private Boolean trangThai = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public DanhMuc getDanhMuc() {
        return danhMuc;
    }

    public void setDanhMuc(DanhMuc danhMuc) {
        this.danhMuc = danhMuc;
    }

    public KieuDang getKieuDang() {
        return kieuDang;
    }

    public void setKieuDang(KieuDang kieuDang) {
        this.kieuDang = kieuDang;
    }

    public Set<KieuDang> getKieuDangs() {
        return kieuDangs;
    }

    public void setKieuDangs(Collection<KieuDang> kieuDangs) {
        this.kieuDangs.clear();
        if (kieuDangs != null) {
            this.kieuDangs.addAll(kieuDangs.stream().filter(java.util.Objects::nonNull).toList());
        }
    }

    public String getTenKieuDangs() {
        if (kieuDangs.isEmpty() && kieuDang != null) {
            return kieuDang.getTenKieuDang();
        }
        return kieuDangs.stream()
                .map(KieuDang::getTenKieuDang)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public BigDecimal getGiaGoc() {
        return giaGoc;
    }

    public void setGiaGoc(BigDecimal giaGoc) {
        this.giaGoc = giaGoc;
    }

    public Boolean getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Boolean trangThai) {
        this.trangThai = trangThai;
    }

    public boolean isDangHoatDong() {
        return Boolean.TRUE.equals(trangThai);
    }
}
