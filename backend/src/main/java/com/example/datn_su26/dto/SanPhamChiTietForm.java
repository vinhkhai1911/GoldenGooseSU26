package com.example.datn_su26.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SanPhamChiTietForm {

    private Integer id;
    private Integer idSanPham;
    private Integer idKichThuoc;
    private Integer idMauSac;
    private List<Integer> idKichThuocs = new ArrayList<>();
    private List<Integer> idMauSacs = new ArrayList<>();
    private Integer idKieuDang;
    private List<Integer> idKieuDangs = new ArrayList<>();
    private Integer idChatLieu;
    private Integer soLuong;
    private BigDecimal giaBan;
    private Boolean trangThai = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdSanPham() {
        return idSanPham;
    }

    public void setIdSanPham(Integer idSanPham) {
        this.idSanPham = idSanPham;
    }

    public Integer getIdKichThuoc() {
        return idKichThuoc;
    }

    public void setIdKichThuoc(Integer idKichThuoc) {
        this.idKichThuoc = idKichThuoc;
    }

    public Integer getIdMauSac() {
        return idMauSac;
    }

    public void setIdMauSac(Integer idMauSac) {
        this.idMauSac = idMauSac;
    }

    public List<Integer> getIdKichThuocs() {
        return idKichThuocs;
    }

    public void setIdKichThuocs(List<Integer> idKichThuocs) {
        this.idKichThuocs = idKichThuocs == null ? new ArrayList<>() : idKichThuocs;
    }

    public List<Integer> getIdMauSacs() {
        return idMauSacs;
    }

    public void setIdMauSacs(List<Integer> idMauSacs) {
        this.idMauSacs = idMauSacs == null ? new ArrayList<>() : idMauSacs;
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

    public Integer getIdChatLieu() {
        return idChatLieu;
    }

    public void setIdChatLieu(Integer idChatLieu) {
        this.idChatLieu = idChatLieu;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getGiaBan() {
        return giaBan;
    }

    public void setGiaBan(BigDecimal giaBan) {
        this.giaBan = giaBan;
    }

    public Boolean getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Boolean trangThai) {
        this.trangThai = trangThai;
    }
}
