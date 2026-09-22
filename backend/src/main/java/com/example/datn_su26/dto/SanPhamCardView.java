package com.example.datn_su26.dto;

import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import java.math.BigDecimal;

public class SanPhamCardView {

    private final SanPham sanPham;
    private final SanPhamChiTiet sanPhamChiTiet;
    private final BigDecimal giaBan;
    private final BigDecimal giaTruocGiam;

    public SanPhamCardView(SanPham sanPham, SanPhamChiTiet sanPhamChiTiet, BigDecimal giaBan) {
        this(sanPham, sanPhamChiTiet, giaBan, null);
    }

    public SanPhamCardView(SanPham sanPham, SanPhamChiTiet sanPhamChiTiet,
                           BigDecimal giaBan, BigDecimal giaTruocGiam) {
        this.sanPham = sanPham;
        this.sanPhamChiTiet = sanPhamChiTiet;
        this.giaBan = giaBan;
        this.giaTruocGiam = giaTruocGiam;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public SanPhamChiTiet getSanPhamChiTiet() {
        return sanPhamChiTiet;
    }

    public BigDecimal getGiaBan() {
        return giaBan;
    }

    /** Giá bán của biến thể trước khi áp mã giảm giá sản phẩm. */
    public BigDecimal getGiaTruocGiam() {
        return giaTruocGiam;
    }

    public boolean isDangGiamGiaSanPham() {
        return giaBan != null && giaTruocGiam != null && giaBan.compareTo(giaTruocGiam) < 0;
    }

    public boolean isCoTheMua() {
        return sanPhamChiTiet != null;
    }
}
