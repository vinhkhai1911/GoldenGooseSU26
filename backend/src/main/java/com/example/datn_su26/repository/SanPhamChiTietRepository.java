package com.example.datn_su26.repository;

import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet, Integer> {

    @EntityGraph(attributePaths = {"sanPham", "chatLieu", "kichThuoc", "mauSac", "kieuDang"})
    List<SanPhamChiTiet> findAllByOrderByIdDesc();

    @Query(value = """
            select sanPhamChiTiet
            from SanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            left join fetch sanPhamChiTiet.kieuDang kieuDang
            where (:keyword is null
                    or lower(coalesce(sanPham.tenSanPham, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(kichThuoc.tenKichThuoc, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(mauSac.tenMau, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(kieuDang.tenKieuDang, '')) like lower(concat('%', :keyword, '%')))
              and (:idSanPham is null or sanPham.id = :idSanPham)
              and (:idKichThuoc is null or kichThuoc.id = :idKichThuoc)
              and (:idMauSac is null or mauSac.id = :idMauSac)
              and (:idKieuDang is null or kieuDang.id = :idKieuDang)
              and (:trangThai is null or sanPhamChiTiet.trangThai = :trangThai)
            """,
            countQuery = """
            select count(sanPhamChiTiet)
            from SanPhamChiTiet sanPhamChiTiet
            left join sanPhamChiTiet.sanPham sanPham
            left join sanPhamChiTiet.kichThuoc kichThuoc
            left join sanPhamChiTiet.mauSac mauSac
            left join sanPhamChiTiet.kieuDang kieuDang
            where (:keyword is null
                    or lower(coalesce(sanPham.tenSanPham, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(kichThuoc.tenKichThuoc, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(mauSac.tenMau, '')) like lower(concat('%', :keyword, '%'))
                    or lower(coalesce(kieuDang.tenKieuDang, '')) like lower(concat('%', :keyword, '%')))
              and (:idSanPham is null or sanPham.id = :idSanPham)
              and (:idKichThuoc is null or kichThuoc.id = :idKichThuoc)
              and (:idMauSac is null or mauSac.id = :idMauSac)
              and (:idKieuDang is null or kieuDang.id = :idKieuDang)
              and (:trangThai is null or sanPhamChiTiet.trangThai = :trangThai)
            """)
    Page<SanPhamChiTiet> findForAdmin(
            @Param("keyword") String keyword,
            @Param("idSanPham") Integer idSanPham,
            @Param("idKichThuoc") Integer idKichThuoc,
            @Param("idMauSac") Integer idMauSac,
            @Param("idKieuDang") Integer idKieuDang,
            @Param("trangThai") Boolean trangThai,
            Pageable pageable);

    @Query("""
            select sanPhamChiTiet
            from SanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPham.danhMuc danhMuc
            left join fetch sanPhamChiTiet.chatLieu chatLieu
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            left join fetch sanPhamChiTiet.kieuDang kieuDang
            where sanPhamChiTiet.trangThai = true
              and sanPham.trangThai = true
              and (danhMuc is null or danhMuc.trangThai = true)
              and coalesce(sanPhamChiTiet.soLuong, 0) > 0
              and sanPhamChiTiet.giaBan is not null
              and sanPhamChiTiet.giaBan > 0
            order by sanPhamChiTiet.id desc
            """)
    List<SanPhamChiTiet> findActiveForSale();

    @Query("""
            select sanPhamChiTiet
            from SanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPham.danhMuc danhMuc
            left join fetch sanPhamChiTiet.chatLieu chatLieu
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            left join fetch sanPhamChiTiet.kieuDang kieuDang
            where sanPhamChiTiet.trangThai = true
              and sanPham.trangThai = true
              and (danhMuc is null or danhMuc.trangThai = true)
              and sanPhamChiTiet.giaBan is not null
              and sanPhamChiTiet.giaBan > 0
            order by sanPhamChiTiet.id desc
            """)
    List<SanPhamChiTiet> findActiveForSelection();

    @Query("""
            select sanPhamChiTiet
            from SanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPham.danhMuc danhMuc
            left join fetch sanPhamChiTiet.chatLieu chatLieu
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            left join fetch sanPhamChiTiet.kieuDang kieuDang
            where sanPhamChiTiet.trangThai = true
              and sanPham.trangThai = true
              and (danhMuc is null or danhMuc.trangThai = true)
              and coalesce(sanPhamChiTiet.soLuong, 0) > 0
              and sanPhamChiTiet.giaBan is not null
              and sanPhamChiTiet.giaBan > 0
              and (
                  lower(coalesce(sanPham.tenSanPham, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(danhMuc.tenDanhMuc, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(kichThuoc.tenKichThuoc, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(mauSac.tenMau, '')) like lower(concat('%', :keyword, '%'))
                  or lower(coalesce(kieuDang.tenKieuDang, '')) like lower(concat('%', :keyword, '%'))
              )
            order by sanPhamChiTiet.id desc
            """)
    List<SanPhamChiTiet> searchActiveForSale(@Param("keyword") String keyword);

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

    @Query("""
            select sanPhamChiTiet
            from SanPhamChiTiet sanPhamChiTiet
            left join fetch sanPhamChiTiet.sanPham sanPham
            left join fetch sanPhamChiTiet.kichThuoc kichThuoc
            left join fetch sanPhamChiTiet.mauSac mauSac
            where sanPhamChiTiet.trangThai = true
              and sanPham.trangThai = true
              and coalesce(sanPhamChiTiet.soLuong, 0) <= :threshold
            order by coalesce(sanPhamChiTiet.soLuong, 0) asc, sanPhamChiTiet.id desc
            """)
    List<SanPhamChiTiet> findLowStockVariants(@Param("threshold") int threshold);

    /** Locks the inventory row while checkout validates it, so the latest SQL Server stock is used. */
    @Query(value = "select so_luong from dbo.san_pham_chi_tiet with (updlock, rowlock) where id_spct = :id", nativeQuery = true)
    Integer lockAndGetCurrentStock(@Param("id") Integer id);

    boolean existsBySanPhamAndKichThuocAndMauSac(
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac);

    boolean existsBySanPhamAndKichThuocAndMauSacAndIdNot(
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac,
            Integer id);

    boolean existsBySanPhamAndKichThuocAndMauSacAndKieuDang(
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac,
            com.example.datn_su26.entity.KieuDang kieuDang);

    boolean existsBySanPhamAndKichThuocAndMauSacAndKieuDangAndIdNot(
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac,
            com.example.datn_su26.entity.KieuDang kieuDang,
            Integer id);
}
