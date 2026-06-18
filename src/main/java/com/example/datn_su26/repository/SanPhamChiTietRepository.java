package com.example.datn_su26.repository;

import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet, Integer> {

    @EntityGraph(attributePaths = {"sanPham", "kichThuoc", "mauSac", "kieuDang"})
    List<SanPhamChiTiet> findAllByOrderByIdDesc();

    @Query("""
            select sanPhamChiTiet
            from SanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            left join fetch sanPhamChiTiet.kieuDang kieuDang
            where lower(coalesce(sanPham.tenSanPham, '')) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(kichThuoc.tenKichThuoc, '')) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(mauSac.tenMau, '')) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(kieuDang.tenKieuDang, '')) like lower(concat('%', :keyword, '%'))
            order by sanPhamChiTiet.id desc
            """)
    List<SanPhamChiTiet> searchByKeyword(@Param("keyword") String keyword);

    boolean existsBySanPhamAndKichThuocAndMauSacAndKieuDang(
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac,
            KieuDang kieuDang);

    boolean existsBySanPhamAndKichThuocAndMauSacAndKieuDangAndIdNot(
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac,
            KieuDang kieuDang,
            Integer id);
}
