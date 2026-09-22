package com.example.datn_su26.repository;

import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.YeuCauTraHang;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface YeuCauTraHangRepository extends JpaRepository<YeuCauTraHang, Integer> {
    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    List<YeuCauTraHang> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    Page<YeuCauTraHang> findAllByOrderByIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    List<YeuCauTraHang> findByNguoiDungOrderByIdDesc(NguoiDung nguoiDung);

    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    List<YeuCauTraHang> findByHoaDon_ClientKeyKhachLeOrderByIdDesc(String clientKeyKhachLe);

    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    List<YeuCauTraHang> findByHoaDonOrderByIdDesc(HoaDon hoaDon);

    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    Optional<YeuCauTraHang> findById(Integer id);

    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    Optional<YeuCauTraHang> findByIdAndNguoiDung(Integer id, NguoiDung nguoiDung);

    @EntityGraph(attributePaths = {"hoaDon", "hoaDon.nguoiDung", "nguoiDung"})
    Optional<YeuCauTraHang> findByIdAndHoaDon_ClientKeyKhachLe(Integer id, String clientKeyKhachLe);

    boolean existsByHoaDonAndTrangThaiNot(HoaDon hoaDon, String trangThai);
}
