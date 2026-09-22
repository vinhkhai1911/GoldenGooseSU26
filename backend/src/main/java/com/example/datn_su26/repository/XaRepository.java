package com.example.datn_su26.repository;

import com.example.datn_su26.entity.Xa;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface XaRepository extends JpaRepository<Xa, Integer> {

    List<Xa> findAllByOrderByTenXaAsc();

    @EntityGraph(attributePaths = {"huyen", "huyen.tinh"})
    List<Xa> findAllByTrangThaiTrueOrderByTenXaAsc();

    @EntityGraph(attributePaths = {"huyen", "huyen.tinh"})
    List<Xa> findByHuyen_Tinh_IdAndTrangThaiTrueOrderByTenXaAsc(Integer idTinh);
}
