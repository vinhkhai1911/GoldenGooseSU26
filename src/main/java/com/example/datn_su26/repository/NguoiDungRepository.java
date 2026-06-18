package com.example.datn_su26.repository;

import com.example.datn_su26.entity.NguoiDung;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Integer> {

    Optional<NguoiDung> findByEmailIgnoreCase(String email);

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
