package com.example.datn_su26.repository;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.ThongBao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {

    List<ThongBao> findTop20ByDoiTuongNhanOrderByNgayTaoDesc(String doiTuongNhan);

    List<ThongBao> findTop20ByDoiTuongNhanAndNguoiDungOrderByNgayTaoDesc(String doiTuongNhan, NguoiDung nguoiDung);

    List<ThongBao> findTop20ByDoiTuongNhanAndClientKeyOrderByNgayTaoDesc(String doiTuongNhan, String clientKey);
}
