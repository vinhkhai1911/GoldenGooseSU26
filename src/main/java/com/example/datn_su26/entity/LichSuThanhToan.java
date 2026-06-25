package com.example.datn_su26.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

@Getter
@Setter
@Entity
@Table(name = "lich_su_thanh_toan")
public class LichSuThanhToan {
    @Id
    @Column(name = "id_lstt", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hoa_don")
    private HoaDon idHoaDon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pttt")
    private PtThanhToan idPttt;

    @Column(name = "so_tien", precision = 18, scale = 2)
    private BigDecimal soTien;

    @Nationalized
    @Column(name = "trang_thai_thanh_toan", length = 30)
    private String trangThaiThanhToan;

    @ColumnDefault("getdate()")
    @Column(name = "ngay_thanh_toan")
    private Instant ngayThanhToan;

}