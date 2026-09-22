package com.example.datn_su26.repository;

import com.example.datn_su26.entity.SanPhamHoanTra;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SanPhamHoanTraRepository extends JpaRepository<SanPhamHoanTra, Integer> {

    @EntityGraph(attributePaths = {
            "chiTietTraHang", "chiTietTraHang.yeuCauTraHang", "sanPhamChiTiet",
            "sanPhamChiTiet.sanPham", "sanPhamChiTiet.kieuDang",
            "sanPhamChiTiet.kichThuoc", "sanPhamChiTiet.mauSac"
    })
    List<SanPhamHoanTra> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {
            "chiTietTraHang", "chiTietTraHang.yeuCauTraHang", "sanPhamChiTiet",
            "sanPhamChiTiet.sanPham", "sanPhamChiTiet.kieuDang",
            "sanPhamChiTiet.kichThuoc", "sanPhamChiTiet.mauSac"
    })
    Page<SanPhamHoanTra> findAllByOrderByIdDesc(Pageable pageable);

    @Query("select coalesce(sum(item.soLuong), 0) from SanPhamHoanTra item")
    long sumQuantity();

    @Query("select count(distinct item.sanPhamChiTiet.id) from SanPhamHoanTra item")
    long countDistinctVariants();
}
