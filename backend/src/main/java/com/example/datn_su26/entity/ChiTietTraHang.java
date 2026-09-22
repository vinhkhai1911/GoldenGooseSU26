package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "chi_tiet_tra_hang")
public class ChiTietTraHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_chi_tiet_tra_hang")
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_yeu_cau_tra_hang", nullable = false)
    private YeuCauTraHang yeuCauTraHang;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_hdct", nullable = false)
    private HoaDonChiTiet hoaDonChiTiet;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    @Column(name = "so_tien_hoan", precision = 18, scale = 2)
    private BigDecimal soTienHoan = BigDecimal.ZERO;

    @Column(name = "nhap_lai_kho")
    private Boolean nhapLaiKho = true;

    public Integer getId() { return id; }
    public YeuCauTraHang getYeuCauTraHang() { return yeuCauTraHang; }
    public void setYeuCauTraHang(YeuCauTraHang yeuCauTraHang) { this.yeuCauTraHang = yeuCauTraHang; }
    public HoaDonChiTiet getHoaDonChiTiet() { return hoaDonChiTiet; }
    public void setHoaDonChiTiet(HoaDonChiTiet hoaDonChiTiet) { this.hoaDonChiTiet = hoaDonChiTiet; }
    public Integer getSoLuong() { return soLuong; }
    public void setSoLuong(Integer soLuong) { this.soLuong = soLuong; }
    public BigDecimal getSoTienHoan() { return soTienHoan == null ? BigDecimal.ZERO : soTienHoan; }
    public void setSoTienHoan(BigDecimal soTienHoan) { this.soTienHoan = soTienHoan == null ? BigDecimal.ZERO : soTienHoan; }
    public Boolean getNhapLaiKho() { return nhapLaiKho; }
    public void setNhapLaiKho(Boolean nhapLaiKho) { this.nhapLaiKho = nhapLaiKho; }
}
