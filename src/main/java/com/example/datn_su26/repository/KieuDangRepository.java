package com.example.datn_su26.repository;

import com.example.datn_su26.entity.KieuDang;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KieuDangRepository extends JpaRepository<KieuDang, Integer> {

    List<KieuDang> findAllByOrderByIdDesc();

    List<KieuDang> findByTenKieuDangContainingIgnoreCaseOrderByIdDesc(String tenKieuDang);

    boolean existsByTenKieuDangIgnoreCase(String tenKieuDang);

    boolean existsByTenKieuDangIgnoreCaseAndIdNot(String tenKieuDang, Integer id);
}
