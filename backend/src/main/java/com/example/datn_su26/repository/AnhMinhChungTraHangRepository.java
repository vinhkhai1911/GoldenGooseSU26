package com.example.datn_su26.repository;

import com.example.datn_su26.entity.AnhMinhChungTraHang;
import com.example.datn_su26.entity.YeuCauTraHang;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnhMinhChungTraHangRepository extends JpaRepository<AnhMinhChungTraHang, Integer> {

    List<AnhMinhChungTraHang> findByYeuCauTraHangOrderByThuTuAscIdAsc(YeuCauTraHang yeuCauTraHang);
}
