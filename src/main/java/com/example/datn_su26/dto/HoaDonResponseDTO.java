package com.example.datn_su26.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class HoaDonResponseDTO {
    private Integer idHoaDon;
    private String tenKhachHang; // Lấy từ NguoiDung
    private BigDecimal tongTien;
    private String trangThaiDon;
    private String ngayTaoFormatted; // Format sẵn ngày tháng cho View
}