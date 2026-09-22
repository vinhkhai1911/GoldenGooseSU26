package com.example.datn_su26.dto;

/**
 * Thông tin liên hệ được phép xem tại màn hình quản lý khách hàng.
 */
public record KhachHangThongTinView(
        Integer id,
        String hoTen,
        String email,
        String soDienThoai) {
}
