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
@Table(name = "ma_giam_gia")
public class MaGiamGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ma_giam_gia")
    private Integer id;

    @Column(name = "ma_code", unique = true, length = 50)
    private String maCode;

    @Column(name = "kieu_giam_gia", length = 20)
    private String kieuGiamGia;

    @Column(name = "gia_tri_giam")
    private BigDecimal giaTriGiam;

    @Column(name = "gia_tri_giam_toi_da")
    private BigDecimal giaTriGiamToiDa;

    @Column(name = "gia_tri_toi_thieu")
    private BigDecimal giaTriToiThieu;

    @Column(name = "so_luong")
    private Integer soLuong;

    @Column(name = "so_luong_da_dung")
    private Integer soLuongDaDung = 0;

    @Column(name = "ngay_bat_dau")
    private LocalDateTime ngayBatDau;

    @Column(name = "ngay_ket_thuc")
    private LocalDateTime ngayKetThuc;

    @Column(name = "trang_thai")
    private Boolean trangThai = true;

    // ── Getters & Setters ──

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public Integer getSoLuongDaDung() {
        return soLuongDaDung;
    }

    public void setSoLuongDaDung(Integer soLuongDaDung) {
        this.soLuongDaDung = soLuongDaDung;
    }

    public LocalDateTime getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(LocalDateTime ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public LocalDateTime getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(LocalDateTime ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }

    public Boolean getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(Boolean trangThai) {
        this.trangThai = trangThai;
    }

    // ── Derived helpers ──

    public boolean isDangHoatDong() {
        return Boolean.TRUE.equals(trangThai);
    }

    public boolean isHetHan() {
        return ngayKetThuc != null && ngayKetThuc.isBefore(LocalDateTime.now());
    }

    public boolean isHetLuot() {
        return soLuong != null && soLuongDaDung != null && soLuongDaDung >= soLuong;
    }

    public boolean isChuaBatDau() {
        return ngayBatDau != null && ngayBatDau.isAfter(LocalDateTime.now());
    }

    public int getSoLuongConLai() {
        int total = soLuong != null ? soLuong : 0;
        int used = soLuongDaDung != null ? soLuongDaDung : 0;
        return Math.max(total - used, 0);
    }

    /**
     * Trạng thái hiển thị tự động dựa trên dữ liệu thực tế.
     */
    public String getTrangThaiHienThi() {
        if (!isDangHoatDong()) return "Ngừng hoạt động";
        if (isHetHan()) return "Hết hạn";
        if (isHetLuot()) return "Hết lượt";
        if (isChuaBatDau()) return "Chưa bắt đầu";
        return "Đang hoạt động";
    }

    /**
     * Mô tả giá trị giảm hiển thị cho giao diện.
     */
    public String getMoTaGiamGia() {
        if ("PERCENT".equalsIgnoreCase(kieuGiamGia)) {
            return giaTriGiam + "%";
        }
        if (giaTriGiam != null) {
            return giaTriGiam.toBigInteger() + "đ";
        }
        return "";
    }
}
