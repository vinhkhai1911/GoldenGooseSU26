package com.example.datn_su26.repository;

import com.example.datn_su26.entity.DanhMuc;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DanhMucRepository extends JpaRepository<DanhMuc, Integer> {

    List<DanhMuc> findAllByOrderByIdDesc();

    List<DanhMuc> findByTenDanhMucContainingIgnoreCaseOrderByIdDesc(String tenDanhMuc);

    boolean existsByTenDanhMucIgnoreCase(String tenDanhMuc);

    boolean existsByTenDanhMucIgnoreCaseAndIdNot(String tenDanhMuc, Integer id);
}
