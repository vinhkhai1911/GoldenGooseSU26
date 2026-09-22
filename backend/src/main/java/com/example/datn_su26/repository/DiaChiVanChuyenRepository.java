package com.example.datn_su26.repository;

import com.example.datn_su26.entity.DiaChiVanChuyen;
import com.example.datn_su26.entity.NguoiDung;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DiaChiVanChuyenRepository extends JpaRepository<DiaChiVanChuyen, Integer> {

    @EntityGraph(attributePaths = {"nguoiDung", "xa", "xa.huyen", "xa.huyen.tinh"})
    Optional<DiaChiVanChuyen> findFirstByNguoiDungAndTrangThaiTrueOrderByIdDesc(NguoiDung nguoiDung);

    @EntityGraph(attributePaths = {"nguoiDung", "xa", "xa.huyen", "xa.huyen.tinh"})
    List<DiaChiVanChuyen> findByNguoiDungOrderByIdDesc(NguoiDung nguoiDung);
}
