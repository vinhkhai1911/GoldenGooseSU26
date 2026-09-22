package com.example.datn_su26.repository;

import com.example.datn_su26.entity.NapTien;
import com.example.datn_su26.entity.NguoiDung;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NapTienRepository extends JpaRepository<NapTien, Integer> {

    @EntityGraph(attributePaths = "nguoiDung")
    List<NapTien> findByNguoiDungOrderByIdDesc(NguoiDung nguoiDung);

    @EntityGraph(attributePaths = "nguoiDung")
    List<NapTien> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "nguoiDung")
    Optional<NapTien> findById(Integer id);

    @EntityGraph(attributePaths = "nguoiDung")
    Optional<NapTien> findByIdAndNguoiDung(Integer id, NguoiDung nguoiDung);
}
