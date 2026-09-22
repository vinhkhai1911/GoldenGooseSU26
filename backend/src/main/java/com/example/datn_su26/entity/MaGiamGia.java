package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "ma_giam_gia")
public class MaGiamGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ma_giam_gia")
    private Integer id;

    @Column(name = "ma_code", unique = true, length = 50)
    private String maCode;

    @Column(name = "ten_giam_gia", length = 200)
    private String tenGiamGia;

    @Column(name = "loai_ma", length = 20)
    private String loaiMa = "CONG_KHAI";

    @Column(name = "kieu_giam_gia", length = 20)
    private String kieuGiamGia;

    @Column(name = "pham_vi_ap_dung", length = 20)
    private String phamViApDung = "HOA_DON";

    @Column(name = "gia_tri_giam", precision = 18, scale = 2)
    private BigDecimal giaTriGiam;

    @Column(name = "gia_tri_giam_toi_da", precision = 18, scale = 2)
    private BigDecimal giaTriGiamToiDa;

    @Column(name = "gia_tri_toi_thieu", precision = 18, scale = 2)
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

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "ma_giam_gia_san_pham_chi_tiet",
            joinColumns = @JoinColumn(name = "id_ma_giam_gia"),
            inverseJoinColumns = @JoinColumn(name = "id_spct"))
    private Set<SanPhamChiTiet> sanPhamChiTiets = new LinkedHashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "ma_giam_gia_khach_hang",
            joinColumns = @JoinColumn(name = "id_ma_giam_gia"),
            inverseJoinColumns = @JoinColumn(name = "id_nguoi_dung"))
    private Set<NguoiDung> khachHangs = new LinkedHashSet<>();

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

    public String getTenGiamGia() {
        return tenGiamGia;
    }

    public void setTenGiamGia(String tenGiamGia) {
        this.tenGiamGia = tenGiamGia;
    }

    public String getLoaiMa() { return loaiMa; }
    public void setLoaiMa(String loaiMa) { this.loaiMa = loaiMa; }
    public boolean isMaCaNhan() { return "CA_NHAN".equalsIgnoreCase(loaiMa); }
    public boolean isMaCongKhai() { return !isMaCaNhan(); }
    public String getLoaiMaHienThi() { return isMaCaNhan() ? "Cá nhân" : "Công khai"; }

    public String getTenHienThi() {
        return tenGiamGia != null && !tenGiamGia.isBlank() ? tenGiamGia : maCode;
    }

    public String getKieuGiamGia() {
        return kieuGiamGia;
    }

    public void setKieuGiamGia(String kieuGiamGia) {
        this.kieuGiamGia = kieuGiamGia;
    }

    public String getPhamViApDung() { return phamViApDung; }
    public void setPhamViApDung(String phamViApDung) { this.phamViApDung = phamViApDung; }
    public boolean isGiamGiaSanPham() { return "SAN_PHAM".equalsIgnoreCase(phamViApDung); }
    public boolean isGiamGiaHoaDon() { return !isGiamGiaSanPham(); }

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

    public Set<SanPhamChiTiet> getSanPhamChiTiets() { return sanPhamChiTiets; }
    public void setSanPhamChiTiets(Set<SanPhamChiTiet> sanPhamChiTiets) {
        this.sanPhamChiTiets = sanPhamChiTiets == null
                ? new LinkedHashSet<>()
                : new LinkedHashSet<>(sanPhamChiTiets);
    }

    public Set<NguoiDung> getKhachHangs() { return khachHangs; }
    public void setKhachHangs(Set<NguoiDung> khachHangs) {
        this.khachHangs = khachHangs == null ? new LinkedHashSet<>() : new LinkedHashSet<>(khachHangs);
    }
    public boolean apDungChoKhachHang(NguoiDung customer) {
        return isMaCongKhai() || (customer != null && customer.getId() != null
                && khachHangs.stream().anyMatch(item -> customer.getId().equals(item.getId())));
    }

    public boolean isDangHoatDong() {
        return Boolean.TRUE.equals(trangThai);
    }

    public boolean isHetHan() {
        return ngayKetThuc != null && !ngayKetThuc.isAfter(LocalDateTime.now());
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

    public String getTrangThaiHienThi() {
        if (!isDangHoatDong()) {
            return "Ngừng hoạt động";
        }
        if (isHetHan()) {
            return "Hết hạn";
        }
        if (isHetLuot()) {
            return "Hết lượt";
        }
        if (isChuaBatDau()) {
            return "Chưa bắt đầu";
        }
        return "Đang hoạt động";
    }

    public String getMoTaGiamGia() {
        if ("PERCENT".equalsIgnoreCase(kieuGiamGia)) {
            return giaTriGiam + "%";
        }
        if (giaTriGiam != null) {
            return giaTriGiam.toBigInteger() + " đ";
        }
        return "";
    }
}
