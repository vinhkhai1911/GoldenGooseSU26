package com.example.datn_su26.dto;

import java.math.BigDecimal;

/** Thông tin khuyến mãi của một biến thể dùng để hiển thị trên thẻ sản phẩm. */
public class ProductPromotionPreview {

    private final BigDecimal giaTruocGiam;
    private final BigDecimal giaSauGiam;
    private final String nhanGiamGia;

    public ProductPromotionPreview(BigDecimal giaTruocGiam, BigDecimal giaSauGiam, String nhanGiamGia) {
        this.giaTruocGiam = giaTruocGiam;
        this.giaSauGiam = giaSauGiam;
        this.nhanGiamGia = nhanGiamGia;
    }

    public BigDecimal getGiaTruocGiam() {
        return giaTruocGiam;
    }

    public BigDecimal getGiaSauGiam() {
        return giaSauGiam;
    }

    public String getNhanGiamGia() {
        return nhanGiamGia;
    }
}
