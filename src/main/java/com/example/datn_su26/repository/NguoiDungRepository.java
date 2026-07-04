package com.example.datn_su26.repository;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Integer> {

    Optional<NguoiDung> findByEmailIgnoreCase(String email);

    List<NguoiDung> findByVaiTroOrderByIdDesc(VaiTro vaiTro);

    @Query("""
            select nguoiDung
            from NguoiDung nguoiDung
            join fetch nguoiDung.vaiTro vaiTro
            where vaiTro = :vaiTro
              and (
                  lower(coalesce(nguoiDung.hoTen, '')) like lower(concat('%', :keyword, '%'))
                  or lower(nguoiDung.email) like lower(concat('%', :keyword, '%'))
              )
            order by nguoiDung.id desc
            """)
    List<NguoiDung> searchByVaiTroAndKeyword(@Param("vaiTro") VaiTro vaiTro, @Param("keyword") String keyword);

    @Query("""
            select nguoiDung
            from NguoiDung nguoiDung
            join fetch nguoiDung.vaiTro vaiTro
            where lower(nguoiDung.email) = lower(:email)
              and nguoiDung.trangThai = true
              and vaiTro.trangThai = true
            """)
    Optional<NguoiDung> findActiveByEmail(@Param("email") String email);
}
