package com.example.datn_su26.repository;

import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.SanPhamChiTiet;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GioHangChiTietRepository extends JpaRepository<GioHangChiTiet, Integer> {

    @EntityGraph(attributePaths = {
            "gioHang",
            "sanPhamChiTiet",
            "sanPhamChiTiet.sanPham",
            "sanPhamChiTiet.kichThuoc",
            "sanPhamChiTiet.mauSac",
            "sanPhamChiTiet.kieuDang"
    })
    List<GioHangChiTiet> findByGioHangOrderByIdDesc(GioHang gioHang);

    @Query("""
            select gioHangChiTiet
            from GioHangChiTiet gioHangChiTiet
            left join fetch gioHangChiTiet.gioHang gioHang
            left join fetch gioHangChiTiet.sanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            left join fetch sanPhamChiTiet.kieuDang kieuDang
            where gioHang = :gioHang
              and (
                  lower(coalesce(sanPham.tenSanPham, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(kichThuoc.tenKichThuoc, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(mauSac.tenMau, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(kieuDang.tenKieuDang, '')) like lower(concat('%', :keyword, '%'))
              )
            order by gioHangChiTiet.id desc
            """)
    List<GioHangChiTiet> searchByGioHangAndKeyword(
            @Param("gioHang") GioHang gioHang,
            @Param("keyword") String keyword);

    Optional<GioHangChiTiet> findByIdAndGioHang(Integer id, GioHang gioHang);

    Optional<GioHangChiTiet> findByGioHangAndSanPhamChiTiet(GioHang gioHang, SanPhamChiTiet sanPhamChiTiet);

    boolean existsByGioHangAndSanPhamChiTiet(GioHang gioHang, SanPhamChiTiet sanPhamChiTiet);

    boolean existsByGioHangAndSanPhamChiTietAndIdNot(
            GioHang gioHang,
            SanPhamChiTiet sanPhamChiTiet,
            Integer id);
}
