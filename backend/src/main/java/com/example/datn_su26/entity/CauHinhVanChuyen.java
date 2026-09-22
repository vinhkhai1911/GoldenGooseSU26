package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "cau_hinh_van_chuyen")
public class CauHinhVanChuyen {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cau_hinh") private Integer id;
    @Column(name = "ma_khu_vuc", nullable = false, unique = true, length = 30) private String maKhuVuc;
    @Column(name = "ten_khu_vuc", nullable = false, length = 120) private String tenKhuVuc;
    @Column(name = "phi_tieu_chuan", nullable = false, precision = 18, scale = 2) private BigDecimal phiTieuChuan;
    @Column(name = "phi_giao_nhanh", nullable = false, precision = 18, scale = 2) private BigDecimal phiGiaoNhanh;
    @Column(name = "so_ngay_toi_thieu", nullable = false) private Integer soNgayToiThieu;
    @Column(name = "so_ngay_toi_da", nullable = false) private Integer soNgayToiDa;
    @Column(name = "trang_thai", nullable = false) private Boolean trangThai = true;
    public Integer getId() { return id; }
    public String getMaKhuVuc() { return maKhuVuc; }
    public void setMaKhuVuc(String maKhuVuc) { this.maKhuVuc = maKhuVuc; }
    public String getTenKhuVuc() { return tenKhuVuc; }
    public void setTenKhuVuc(String tenKhuVuc) { this.tenKhuVuc = tenKhuVuc; }
    public BigDecimal getPhiTieuChuan() { return phiTieuChuan; }
    public void setPhiTieuChuan(BigDecimal phiTieuChuan) { this.phiTieuChuan = phiTieuChuan; }
    public BigDecimal getPhiGiaoNhanh() { return phiGiaoNhanh; }
    public void setPhiGiaoNhanh(BigDecimal phiGiaoNhanh) { this.phiGiaoNhanh = phiGiaoNhanh; }
    public Integer getSoNgayToiThieu() { return soNgayToiThieu; }
    public void setSoNgayToiThieu(Integer soNgayToiThieu) { this.soNgayToiThieu = soNgayToiThieu; }
    public Integer getSoNgayToiDa() { return soNgayToiDa; }
    public void setSoNgayToiDa(Integer soNgayToiDa) { this.soNgayToiDa = soNgayToiDa; }
    public Boolean getTrangThai() { return trangThai; }
    public void setTrangThai(Boolean trangThai) { this.trangThai = trangThai; }
    public boolean isDangHoatDong() { return Boolean.TRUE.equals(trangThai); }
}
