package com.example.datn_su26.repository;

import com.example.datn_su26.entity.Tinh;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TinhRepository extends JpaRepository<Tinh, Integer> {

    List<Tinh> findAllByOrderByTenTinhAsc();
}
