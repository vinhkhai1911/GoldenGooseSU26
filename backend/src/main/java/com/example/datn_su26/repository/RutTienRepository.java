package com.example.datn_su26.repository;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.RutTien;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RutTienRepository extends JpaRepository<RutTien, Integer> {
    List<RutTien> findAllByOrderByIdDesc();
    List<RutTien> findByNguoiDungOrderByIdDesc(NguoiDung nguoiDung);
    Optional<RutTien> findByIdAndNguoiDung(Integer id, NguoiDung nguoiDung);
}
