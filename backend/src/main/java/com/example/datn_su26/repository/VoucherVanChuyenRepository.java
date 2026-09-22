package com.example.datn_su26.repository;
import com.example.datn_su26.entity.VoucherVanChuyen;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface VoucherVanChuyenRepository extends JpaRepository<VoucherVanChuyen, Integer> {
    Optional<VoucherVanChuyen> findByMaCodeIgnoreCase(String maCode);
}
