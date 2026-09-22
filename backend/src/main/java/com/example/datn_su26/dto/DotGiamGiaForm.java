package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

public class DotGiamGiaForm {
    private String maDot;
    private String tenDot;
    private String kieuGiamGia = "PERCENT";
    private BigDecimal giaTriGiam;
    private String ngayBatDau;
    private String ngayKetThuc;
    private Boolean trangThai = true;
    private Set<Integer> idSanPhams = new LinkedHashSet<>();
    private Set<Integer> idSanPhamChiTiets = new LinkedHashSet<>();

    public String getMaDot() { return maDot; }
    public void setMaDot(String maDot) { this.maDot = maDot; }
    public String getTenDot() { return tenDot; }
    public void setTenDot(String tenDot) { this.tenDot = tenDot; }
    public String getKieuGiamGia() { return kieuGiamGia; }
    public void setKieuGiamGia(String kieuGiamGia) { this.kieuGiamGia = kieuGiamGia; }
    public BigDecimal getGiaTriGiam() { return giaTriGiam; }
    public void setGiaTriGiam(BigDecimal giaTriGiam) { this.giaTriGiam = giaTriGiam; }
    public String getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(String ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public String getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(String ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
    public Set<Integer> getIdSanPhams() { return idSanPhams; }
    public void setIdSanPhams(Set<Integer> idSanPhams) { this.idSanPhams = idSanPhams; }
    public Set<Integer> getIdSanPhamChiTiets() { return idSanPhamChiTiets; }
    public void setIdSanPhamChiTiets(Set<Integer> idSanPhamChiTiets) { this.idSanPhamChiTiets = idSanPhamChiTiets; }
}
