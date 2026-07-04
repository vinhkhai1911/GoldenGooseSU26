package com.example.datn_su26.dto;

import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import java.math.BigDecimal;

public class SanPhamCardView {

    private final SanPham sanPham;
    private final SanPhamChiTiet sanPhamChiTiet;
    private final BigDecimal giaBan;

    public SanPhamCardView(SanPham sanPham, SanPhamChiTiet sanPhamChiTiet, BigDecimal giaBan) {
        this.sanPham = sanPham;
        this.sanPhamChiTiet = sanPhamChiTiet;
        this.giaBan = giaBan;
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

    public boolean isCoTheMua() {
        return sanPhamChiTiet != null;
    }
}
