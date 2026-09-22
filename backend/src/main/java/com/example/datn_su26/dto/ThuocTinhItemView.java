package com.example.datn_su26.dto;

public record ThuocTinhItemView(Integer id, String ten, Boolean trangThai) {

    public boolean dangHoatDong() {
        return Boolean.TRUE.equals(trangThai);
    }
}
