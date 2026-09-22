package com.example.datn_su26.repository;
import com.example.datn_su26.entity.CauHinhVanChuyen;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CauHinhVanChuyenRepository extends JpaRepository<CauHinhVanChuyen, Integer> {
    Optional<CauHinhVanChuyen> findByMaKhuVucAndTrangThaiTrue(String maKhuVuc);
    List<CauHinhVanChuyen> findAllByOrderByIdAsc();
}
