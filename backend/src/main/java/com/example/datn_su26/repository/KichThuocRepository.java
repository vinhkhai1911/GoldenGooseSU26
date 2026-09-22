package com.example.datn_su26.repository;

import com.example.datn_su26.entity.KichThuoc;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KichThuocRepository extends JpaRepository<KichThuoc, Integer> {

    List<KichThuoc> findAllByOrderByIdDesc();

    List<KichThuoc> findByTenKichThuocContainingIgnoreCaseOrderByIdDesc(String tenKichThuoc);

    boolean existsByTenKichThuocIgnoreCase(String tenKichThuoc);

    boolean existsByTenKichThuocIgnoreCaseAndIdNot(String tenKichThuoc, Integer id);
}
