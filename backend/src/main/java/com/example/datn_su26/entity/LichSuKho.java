package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "lich_su_kho")
public class LichSuKho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lich_su_kho")
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_spct", nullable = false)
    private SanPhamChiTiet sanPhamChiTiet;

    @Column(name = "loai", nullable = false, length = 50)
    private String loai;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    @Column(name = "nguoi_thuc_hien", nullable = false, length = 150)
    private String nguoiThucHien;

    @Column(name = "ngay_tao", nullable = false)
    private LocalDateTime ngayTao;

    @PrePersist
    void initializeCreatedAt() {
        if (ngayTao == null) {
            ngayTao = LocalDateTime.now();
        }
    }

    public Integer getId() { return id; }
    public SanPhamChiTiet getSanPhamChiTiet() { return sanPhamChiTiet; }
    public void setSanPhamChiTiet(SanPhamChiTiet sanPhamChiTiet) { this.sanPhamChiTiet = sanPhamChiTiet; }
    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }
    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }
    public String getNguoiThucHien() { return nguoiThucHien; }
    public void setNguoiThucHien(String nguoiThucHien) { this.nguoiThucHien = nguoiThucHien; }
    public LocalDateTime getNgayTao() { return ngayTao; }
}
