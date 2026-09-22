package com.example.datn_su26.repository;

import com.example.datn_su26.entity.Huyen;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HuyenRepository extends JpaRepository<Huyen, Integer> {

    List<Huyen> findAllByOrderByTenHuyenAsc();
}
