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
import java.time.LocalDateTime;

@Entity
@Table(name = "yeu_cau_tra_hang")
public class YeuCauTraHang {

    public static final String CHO_XAC_NHAN = "CHO_XAC_NHAN";
    public static final String DA_XAC_NHAN = "DA_XAC_NHAN";
    public static final String DANG_GUI_HANG = "DANG_GUI_HANG";
    public static final String DA_NHAN_HANG = "DA_NHAN_HANG";
    public static final String DANG_KIEM_TRA = "DANG_KIEM_TRA";
    public static final String DA_HOAN_TIEN = "DA_HOAN_TIEN";
    public static final String TU_CHOI = "TU_CHOI";
    public static final String DA_HUY = "DA_HUY";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_yeu_cau_tra_hang")
    private Integer id;

    @Column(name = "ma_yeu_cau", nullable = false, unique = true, length = 30)
    private String maYeuCau;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_hoa_don", nullable = false)
    private HoaDon hoaDon;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_nguoi_dung")
    private NguoiDung nguoiDung;

    @Column(name = "ly_do", nullable = false, length = 100)
    private String lyDo;

    @Column(name = "ghi_chu", length = 1000)
    private String ghiChu;

    @Column(name = "duong_dan_minh_chung", length = 500)
    private String duongDanMinhChung;

    @Column(name = "trang_thai", nullable = false, length = 30)
    private String trangThai = CHO_XAC_NHAN;

    @Column(name = "so_tien_hoan", precision = 18, scale = 2)
    private BigDecimal soTienHoan = BigDecimal.ZERO;

    @Column(name = "phuong_thuc_hoan", length = 100)
    private String phuongThucHoan;

    @Column(name = "ngan_hang_hoan", length = 100)
    private String nganHangHoan;

    @Column(name = "so_tai_khoan_hoan", length = 50)
    private String soTaiKhoanHoan;

    @Column(name = "ten_chu_tai_khoan_hoan", length = 150)
    private String tenChuTaiKhoanHoan;

    @Column(name = "ly_do_tu_choi", length = 1000)
    private String lyDoTuChoi;

    @Column(name = "ket_qua_kiem_tra", length = 100)
    private String ketQuaKiemTra;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao = LocalDateTime.now();

    @Column(name = "ngay_cap_nhat")
    private LocalDateTime ngayCapNhat = LocalDateTime.now();

    public Integer getId() { return id; }
    public String getMaYeuCau() { return maYeuCau; }
    public void setMaYeuCau(String maYeuCau) { this.maYeuCau = maYeuCau; }
    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public String getDuongDanMinhChung() { return duongDanMinhChung; }
    public void setDuongDanMinhChung(String duongDanMinhChung) { this.duongDanMinhChung = duongDanMinhChung; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; this.ngayCapNhat = LocalDateTime.now(); }
    public BigDecimal getSoTienHoan() { return soTienHoan == null ? BigDecimal.ZERO : soTienHoan; }
    public void setSoTienHoan(BigDecimal soTienHoan) { this.soTienHoan = soTienHoan == null ? BigDecimal.ZERO : soTienHoan; }
    public String getPhuongThucHoan() { return phuongThucHoan; }
    public void setPhuongThucHoan(String phuongThucHoan) { this.phuongThucHoan = phuongThucHoan; }
    public String getNganHangHoan() { return nganHangHoan; }
    public void setNganHangHoan(String nganHangHoan) { this.nganHangHoan = nganHangHoan; }
    public String getSoTaiKhoanHoan() { return soTaiKhoanHoan; }
    public void setSoTaiKhoanHoan(String soTaiKhoanHoan) { this.soTaiKhoanHoan = soTaiKhoanHoan; }
    public String getTenChuTaiKhoanHoan() { return tenChuTaiKhoanHoan; }
    public void setTenChuTaiKhoanHoan(String tenChuTaiKhoanHoan) { this.tenChuTaiKhoanHoan = tenChuTaiKhoanHoan; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
    public String getKetQuaKiemTra() { return ketQuaKiemTra; }
    public void setKetQuaKiemTra(String ketQuaKiemTra) { this.ketQuaKiemTra = ketQuaKiemTra; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
    public LocalDateTime getNgayCapNhat() { return ngayCapNhat; }
    public void setNgayCapNhat(LocalDateTime ngayCapNhat) { this.ngayCapNhat = ngayCapNhat; }

    public String getTrangThaiHienThi() {
        return switch (trangThai == null ? "" : trangThai) {
            case DA_XAC_NHAN -> "Đã xác nhận";
            case DANG_GUI_HANG -> "Đang gửi hàng về";
            case DA_NHAN_HANG -> "Đã nhận hàng";
            case DANG_KIEM_TRA -> "Đang kiểm tra";
            case DA_HOAN_TIEN -> "Đã hoàn tiền";
            case TU_CHOI -> "Từ chối trả hàng";
            case DA_HUY -> "Đã hủy";
            default -> "Chờ xác nhận";
        };
    }
}
