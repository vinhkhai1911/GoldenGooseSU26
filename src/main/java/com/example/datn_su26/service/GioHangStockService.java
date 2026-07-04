package com.example.datn_su26.service;

import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import org.springframework.stereotype.Service;

@Service
public class GioHangStockService {

    public static final String RESERVED_CART_STATUS = "DANG_SU_DUNG";

    private final GioHangChiTietRepository gioHangChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;

    public GioHangStockService(
            GioHangChiTietRepository gioHangChiTietRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository) {
        this.gioHangChiTietRepository = gioHangChiTietRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
    }

    public boolean isStockReserved(GioHang gioHang) {
        return gioHang != null && RESERVED_CART_STATUS.equals(gioHang.getTrangThai());
    }

    public void reserveStock(SanPhamChiTiet sanPhamChiTiet, Integer quantity) {
        adjustStock(sanPhamChiTiet, quantity == null ? null : -quantity);
    }

    public void releaseStock(SanPhamChiTiet sanPhamChiTiet, Integer quantity) {
        adjustStock(sanPhamChiTiet, quantity);
    }

    public boolean releaseReservedCart(GioHang gioHang) {
        if (!isStockReserved(gioHang)) {
            return false;
        }

        boolean released = false;
        for (GioHangChiTiet item : gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang)) {
            if (item.getSanPhamChiTiet() == null || item.getSoLuong() == null || item.getSoLuong() <= 0) {
                continue;
            }
            releaseStock(item.getSanPhamChiTiet(), item.getSoLuong());
            released = true;
        }
        return released;
    }

    public void reserveCart(GioHang gioHang) {
        if (gioHang == null) {
            return;
        }

        for (GioHangChiTiet item : gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang)) {
            reserveStock(item.getSanPhamChiTiet(), item.getSoLuong());
        }
    }

    public String validateCanReserveCart(GioHang gioHang) {
        if (gioHang == null) {
            return null;
        }

        for (GioHangChiTiet item : gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang)) {
            SanPhamChiTiet sanPhamChiTiet = item.getSanPhamChiTiet();
            Integer quantity = item.getSoLuong();
            if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
                continue;
            }

            int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
            if (quantity > stock) {
                return "Số lượng trong giỏ không được vượt quá tồn kho hiện tại.";
            }
        }
        return null;
    }

    private void adjustStock(SanPhamChiTiet sanPhamChiTiet, Integer delta) {
        if (sanPhamChiTiet == null || delta == null || delta == 0) {
            return;
        }

        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        sanPhamChiTiet.setSoLuong(stock + delta);
        sanPhamChiTietRepository.save(sanPhamChiTiet);
    }
}
