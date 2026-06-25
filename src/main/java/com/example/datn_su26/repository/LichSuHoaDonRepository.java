package com.example.datn_su26.repository;

import java.util.List;

import com.example.datn_su26.entity.LichSuHoaDon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LichSuHoaDonRepository extends JpaRepository<LichSuHoaDon, Integer> {
    List<LichSuHoaDon> findByHoaDon_IdHoaDonOrderByNgayCapNhatDesc(Integer idHoaDon);
}
