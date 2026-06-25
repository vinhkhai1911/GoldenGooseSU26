package com.example.datn_su26.repository;

import java.util.List;

import com.example.datn_su26.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {
    List<HoaDon> findByTrangThaiDonOrderByNgayTaoDesc(String trangThaiDon);
}