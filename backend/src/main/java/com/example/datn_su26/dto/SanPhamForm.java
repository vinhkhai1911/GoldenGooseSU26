package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SanPhamForm {

    private Integer id;
    private Integer idDanhMuc;
    private Integer idKieuDang;
    private List<Integer> idKieuDangs = new ArrayList<>();
    private String tenSanPham;
    private BigDecimal giaGoc;
    private Boolean trangThai = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdDanhMuc() {
        return idDanhMuc;
    }

    public void setIdDanhMuc(Integer idDanhMuc) {
        this.idDanhMuc = idDanhMuc;
    }

    public Integer getIdKieuDang() {
        return idKieuDang;
    }

    public void setIdKieuDang(Integer idKieuDang) {
        this.idKieuDang = idKieuDang;
    }

    public List<Integer> getIdKieuDangs() {
        return idKieuDangs;
    }

    public void setIdKieuDangs(List<Integer> idKieuDangs) {
        this.idKieuDangs = idKieuDangs == null ? new ArrayList<>() : idKieuDangs;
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
}
