package com.example.datn_su26.repository;

import com.example.datn_su26.entity.LichSuTraHang;
import com.example.datn_su26.entity.YeuCauTraHang;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LichSuTraHangRepository extends JpaRepository<LichSuTraHang, Integer> {
    List<LichSuTraHang> findByYeuCauTraHangOrderByIdAsc(YeuCauTraHang yeuCauTraHang);
}
