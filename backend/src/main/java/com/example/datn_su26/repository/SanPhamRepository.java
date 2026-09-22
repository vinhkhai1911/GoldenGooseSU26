package com.example.datn_su26.repository;

import com.example.datn_su26.entity.SanPham;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPham, Integer> {

    @EntityGraph(attributePaths = {"danhMuc", "kieuDang", "kieuDangs"})
    List<SanPham> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"danhMuc", "kieuDang", "kieuDangs"})
    @Query("""
            select sanPham
            from SanPham sanPham
            left join fetch sanPham.danhMuc danhMuc
            left join fetch sanPham.kieuDang kieuDang
            where sanPham.trangThai = true
              and (danhMuc is null or danhMuc.trangThai = true)
            order by sanPham.id desc
            """)
    List<SanPham> findActiveForStorefront();

    @EntityGraph(attributePaths = {"danhMuc", "kieuDang", "kieuDangs"})
    @Query("""
            select sanPham
            from SanPham sanPham
            left join fetch sanPham.danhMuc danhMuc
            left join fetch sanPham.kieuDang kieuDang
            where lower(sanPham.tenSanPham) like lower(concat('%', :keyword, '%'))
               or lower(coalesce(danhMuc.tenDanhMuc, '')) like lower(concat('%', :keyword, '%'))
            order by sanPham.id desc
            """)
    List<SanPham> searchByKeyword(@Param("keyword") String keyword);

    @EntityGraph(attributePaths = {"danhMuc", "kieuDang", "kieuDangs"})
    @Query("""
            select sanPham
            from SanPham sanPham
            left join fetch sanPham.danhMuc danhMuc
            left join fetch sanPham.kieuDang kieuDang
            where sanPham.trangThai = true
              and (danhMuc is null or danhMuc.trangThai = true)
              and (
                  lower(coalesce(sanPham.tenSanPham, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(danhMuc.tenDanhMuc, '')) like lower(concat('%', :keyword, '%'))
              )
            order by sanPham.id desc
            """)
    List<SanPham> searchActiveForStorefront(@Param("keyword") String keyword);

    boolean existsByTenSanPhamIgnoreCase(String tenSanPham);

    boolean existsByTenSanPhamIgnoreCaseAndIdNot(String tenSanPham, Integer id);

    @Override
    @EntityGraph(attributePaths = {"danhMuc", "kieuDang", "kieuDangs"})
    Optional<SanPham> findById(Integer id);
}
