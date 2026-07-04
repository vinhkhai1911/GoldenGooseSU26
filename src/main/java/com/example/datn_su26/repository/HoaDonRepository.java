package com.example.datn_su26.repository;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.NguoiDung;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {

    @EntityGraph(attributePaths = {"nguoiDung", "maGiamGia", "xaGiaoHang", "xaGiaoHang.huyen", "xaGiaoHang.huyen.tinh"})
    Optional<HoaDon> findById(Integer id);

    @EntityGraph(attributePaths = {"nguoiDung", "maGiamGia", "xaGiaoHang", "xaGiaoHang.huyen", "xaGiaoHang.huyen.tinh"})
    List<HoaDon> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"nguoiDung", "maGiamGia", "xaGiaoHang", "xaGiaoHang.huyen", "xaGiaoHang.huyen.tinh"})
    List<HoaDon> findByNguoiDungOrderByIdDesc(NguoiDung nguoiDung);

    @EntityGraph(attributePaths = {"nguoiDung", "maGiamGia", "xaGiaoHang", "xaGiaoHang.huyen", "xaGiaoHang.huyen.tinh"})
    Optional<HoaDon> findByIdAndNguoiDung(Integer id, NguoiDung nguoiDung);

    @EntityGraph(attributePaths = {"nguoiDung", "maGiamGia", "xaGiaoHang", "xaGiaoHang.huyen", "xaGiaoHang.huyen.tinh"})
    List<HoaDon> findByClientKeyKhachLeOrderByIdDesc(String clientKeyKhachLe);

    @EntityGraph(attributePaths = {"nguoiDung", "maGiamGia", "xaGiaoHang", "xaGiaoHang.huyen", "xaGiaoHang.huyen.tinh"})
    Optional<HoaDon> findByIdAndClientKeyKhachLe(Integer id, String clientKeyKhachLe);

    @Query("""
            select hoaDon
            from HoaDon hoaDon
            left join fetch hoaDon.nguoiDung nguoiDung
            left join fetch hoaDon.maGiamGia maGiamGia
            left join fetch hoaDon.xaGiaoHang xaGiaoHang
            left join fetch xaGiaoHang.huyen huyen
            left join fetch huyen.tinh tinh
            where lower(coalesce(nguoiDung.hoTen, '')) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(nguoiDung.email, '')) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(hoaDon.trangThaiDon, '')) like lower(concat('%', :keyword, '%'))
            order by hoaDon.id desc
            """)
    List<HoaDon> searchByKeyword(@Param("keyword") String keyword);
}
