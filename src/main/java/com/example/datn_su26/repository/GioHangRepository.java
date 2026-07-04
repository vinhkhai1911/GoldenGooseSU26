package com.example.datn_su26.repository;

import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.NguoiDung;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GioHangRepository extends JpaRepository<GioHang, Integer> {

    @EntityGraph(attributePaths = "nguoiDung")
    List<GioHang> findAllByOrderByIdDesc();

    @Query("""
            select gioHang
            from GioHang gioHang
            left join fetch gioHang.nguoiDung nguoiDung
            where lower(coalesce(nguoiDung.hoTen, '')) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(nguoiDung.email, '')) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(gioHang.trangThai, '')) like lower(concat('%', :keyword, '%'))
            order by gioHang.id desc
            """)
    List<GioHang> searchByKeyword(@Param("keyword") String keyword);

    boolean existsByNguoiDungAndTrangThaiIgnoreCase(NguoiDung nguoiDung, String trangThai);

    boolean existsByNguoiDungAndTrangThaiIgnoreCaseAndIdNot(NguoiDung nguoiDung, String trangThai, Integer id);

    Optional<GioHang> findFirstByNguoiDungAndTrangThaiIgnoreCase(NguoiDung nguoiDung, String trangThai);

    Optional<GioHang> findFirstByClientKeyAndTrangThaiIgnoreCase(String clientKey, String trangThai);
}
