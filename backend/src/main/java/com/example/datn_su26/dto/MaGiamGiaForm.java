package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

public class MaGiamGiaForm {

    private Integer id;
    private String tenGiamGia;
    private String loaiMa = "CONG_KHAI";
    private String maCode;
    private String kieuGiamGia = "PERCENT";
    private String phamViApDung = "HOA_DON";
    private BigDecimal giaTriGiam;
    private BigDecimal giaTriGiamToiDa;
    private BigDecimal giaTriToiThieu;
    private Integer soLuong;
    private String ngayBatDau;
    private String ngayKetThuc;
    private Boolean trangThai = true;
    private Set<Integer> idSanPhamChiTiets = new LinkedHashSet<>();
    private Set<Integer> idKhachHangs = new LinkedHashSet<>();

    // ── Getters & Setters ──

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTenGiamGia() {
        return tenGiamGia;
    }

    public void setTenGiamGia(String tenGiamGia) {
        this.tenGiamGia = tenGiamGia;
    }

    public String getLoaiMa() { return loaiMa; }
    public void setLoaiMa(String loaiMa) { this.loaiMa = loaiMa; }

    public String getMaCode() {
        return maCode;
    }

    public void setMaCode(String maCode) {
        this.maCode = maCode;
    }

    public String getKieuGiamGia() {
        return kieuGiamGia;
    }

    public void setKieuGiamGia(String kieuGiamGia) {
        this.kieuGiamGia = kieuGiamGia;
    }

    public String getPhamViApDung() { return phamViApDung; }
    public void setPhamViApDung(String phamViApDung) { this.phamViApDung = phamViApDung; }

    public BigDecimal getGiaTriGiam() {
        return giaTriGiam;
    }

    public void setGiaTriGiam(BigDecimal giaTriGiam) {
        this.giaTriGiam = giaTriGiam;
    }

    public BigDecimal getGiaTriGiamToiDa() {
        return giaTriGiamToiDa;
    }

    public void setGiaTriGiamToiDa(BigDecimal giaTriGiamToiDa) {
        this.giaTriGiamToiDa = giaTriGiamToiDa;
    }

    public BigDecimal getGiaTriToiThieu() {
        return giaTriToiThieu;
    }

    public void setGiaTriToiThieu(BigDecimal giaTriToiThieu) {
        this.giaTriToiThieu = giaTriToiThieu;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public String getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(String ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public String getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(String ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }

    public Boolean getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Boolean trangThai) {
        this.trangThai = trangThai;
    }

    public Set<Integer> getIdSanPhamChiTiets() { return idSanPhamChiTiets; }
    public void setIdSanPhamChiTiets(Set<Integer> idSanPhamChiTiets) { this.idSanPhamChiTiets = idSanPhamChiTiets; }
    public Set<Integer> getIdKhachHangs() { return idKhachHangs; }
    public void setIdKhachHangs(Set<Integer> idKhachHangs) { this.idKhachHangs = idKhachHangs; }
}
