package com.example.datn_su26.repository;

import com.example.datn_su26.entity.LichSuKho;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LichSuKhoRepository extends JpaRepository<LichSuKho, Integer> {
    List<LichSuKho> findTop100ByOrderByNgayTaoDesc();
}
