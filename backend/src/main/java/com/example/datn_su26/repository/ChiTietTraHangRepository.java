package com.example.datn_su26.repository;

import com.example.datn_su26.entity.ChiTietTraHang;
import com.example.datn_su26.entity.YeuCauTraHang;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChiTietTraHangRepository extends JpaRepository<ChiTietTraHang, Integer> {
    @EntityGraph(attributePaths = {
            "hoaDonChiTiet",
            "hoaDonChiTiet.sanPhamChiTiet",
            "hoaDonChiTiet.sanPhamChiTiet.sanPham",
            "hoaDonChiTiet.sanPhamChiTiet.kichThuoc",
            "hoaDonChiTiet.sanPhamChiTiet.mauSac"
    })
    List<ChiTietTraHang> findByYeuCauTraHangOrderByIdAsc(YeuCauTraHang yeuCauTraHang);
}
