package com.example.datn_su26.repository;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.SanPhamChiTiet;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HoaDonChiTietRepository extends JpaRepository<HoaDonChiTiet, Integer> {

    @EntityGraph(attributePaths = {
            "hoaDon",
            "sanPhamChiTiet",
            "sanPhamChiTiet.sanPham",
            "sanPhamChiTiet.kichThuoc",
            "sanPhamChiTiet.mauSac",
            "sanPhamChiTiet.kieuDang"
    })
    List<HoaDonChiTiet> findByHoaDonOrderByIdDesc(HoaDon hoaDon);

    @Query("""
            select hoaDonChiTiet
            from HoaDonChiTiet hoaDonChiTiet
            left join fetch hoaDonChiTiet.hoaDon hoaDon
            left join fetch hoaDonChiTiet.sanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            left join fetch sanPhamChiTiet.kieuDang kieuDang
            where hoaDon = :hoaDon
              and (
                  lower(coalesce(sanPham.tenSanPham, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(kichThuoc.tenKichThuoc, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(mauSac.tenMau, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(kieuDang.tenKieuDang, '')) like lower(concat('%', :keyword, '%'))
              )
            order by hoaDonChiTiet.id desc
            """)
    List<HoaDonChiTiet> searchByHoaDonAndKeyword(
            @Param("hoaDon") HoaDon hoaDon,
            @Param("keyword") String keyword);

    Optional<HoaDonChiTiet> findByIdAndHoaDon(Integer id, HoaDon hoaDon);

    Optional<HoaDonChiTiet> findByHoaDonAndSanPhamChiTiet(HoaDon hoaDon, SanPhamChiTiet sanPhamChiTiet);

    boolean existsByHoaDonAndSanPhamChiTiet(HoaDon hoaDon, SanPhamChiTiet sanPhamChiTiet);

    boolean existsByHoaDonAndSanPhamChiTietAndIdNot(
            HoaDon hoaDon,
            SanPhamChiTiet sanPhamChiTiet,
            Integer id);
}
