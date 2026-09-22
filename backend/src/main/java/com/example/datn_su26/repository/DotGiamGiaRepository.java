package com.example.datn_su26.repository;

import com.example.datn_su26.entity.DotGiamGia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DotGiamGiaRepository extends JpaRepository<DotGiamGia, Integer> {
    List<DotGiamGia> findAllByOrderByIdDesc();
    boolean existsByMaDotIgnoreCase(String maDot);
    Optional<DotGiamGia> findByMaDotIgnoreCase(String maDot);
}
