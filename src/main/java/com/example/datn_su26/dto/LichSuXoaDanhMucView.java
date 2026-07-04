package com.example.datn_su26.dto;

import java.time.LocalDateTime;

public record LichSuXoaDanhMucView(
        Integer id,
        Integer idDanhMucCu,
        String tenDanhMuc,
        String nguoiXoa,
        LocalDateTime ngayXoa) {
}
