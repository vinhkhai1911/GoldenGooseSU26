package com.example.datn_su26.dto;

public class HoaDonForm {

    private Integer id;
    private Integer idNguoiDung;
    private Integer idMaGiamGia;
    private String trangThaiDon = "CHO_XAC_NHAN";

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdNguoiDung() {
        return idNguoiDung;
    }

    public void setIdNguoiDung(Integer idNguoiDung) {
        this.idNguoiDung = idNguoiDung;
    }

    public Integer getIdMaGiamGia() {
        return idMaGiamGia;
    }

    public void setIdMaGiamGia(Integer idMaGiamGia) {
        this.idMaGiamGia = idMaGiamGia;
    }

    public String getTrangThaiDon() {
        return trangThaiDon;
    }

    public void setTrangThaiDon(String trangThaiDon) {
        this.trangThaiDon = trangThaiDon;
    }
}
