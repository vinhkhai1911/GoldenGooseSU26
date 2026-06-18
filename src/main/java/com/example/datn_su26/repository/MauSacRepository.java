package com.example.datn_su26.repository;

import com.example.datn_su26.entity.MauSac;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MauSacRepository extends JpaRepository<MauSac, Integer> {

    List<MauSac> findAllByOrderByIdDesc();

    List<MauSac> findByTenMauContainingIgnoreCaseOrderByIdDesc(String tenMau);

    boolean existsByTenMauIgnoreCase(String tenMau);

    boolean existsByTenMauIgnoreCaseAndIdNot(String tenMau, Integer id);
}
