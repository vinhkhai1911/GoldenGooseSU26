package com.example.datn_su26.repository;

import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.SanPham;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HinhAnhSanPhamRepository extends JpaRepository<HinhAnhSanPham, Integer> {

    List<HinhAnhSanPham> findBySanPhamOrderByIdDesc(SanPham sanPham);

    Optional<HinhAnhSanPham> findByIdAndSanPham(Integer id, SanPham sanPham);
}
