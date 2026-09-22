package com.example.datn_su26.repository;

import com.example.datn_su26.entity.MaGiamGia;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MaGiamGiaRepository extends JpaRepository<MaGiamGia, Integer> {

    List<MaGiamGia> findAllByOrderByIdDesc();

    @Query("SELECT m FROM MaGiamGia m WHERE LOWER(m.maCode) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY m.id DESC")
    List<MaGiamGia> searchByMaCode(@Param("keyword") String keyword);

    @Query("""
            SELECT m FROM MaGiamGia m
            WHERE m.ngayKetThuc IS NULL OR m.ngayKetThuc > :now
            ORDER BY m.id DESC
            """)
    List<MaGiamGia> findAllNotExpiredByOrderByIdDesc(@Param("now") LocalDateTime now);

    @Query("""
            SELECT m FROM MaGiamGia m
            WHERE LOWER(m.maCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
              AND (m.ngayKetThuc IS NULL OR m.ngayKetThuc > :now)
            ORDER BY m.id DESC
            """)
    List<MaGiamGia> searchNotExpiredByMaCode(
            @Param("keyword") String keyword,
            @Param("now") LocalDateTime now);

    boolean existsByMaCodeIgnoreCase(String maCode);

    boolean existsByMaCodeIgnoreCaseAndIdNot(String maCode, Integer id);
}
