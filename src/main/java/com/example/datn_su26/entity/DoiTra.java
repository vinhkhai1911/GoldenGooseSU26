package com.example.datn_su26.entity;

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
@Table(name = "doi_tra")
public class DoiTra {
    @Id
    @Column(name = "id_doi_tra", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hoa_don")
    private HoaDon idHoaDon;

    @Nationalized
    @Column(name = "ly_do")
    private String lyDo;

    @Nationalized
    @Column(name = "trang_thai", length = 30)
    private String trangThai;

    @ColumnDefault("getdate()")
    @Column(name = "ngay_yeu_cau")
    private Instant ngayYeuCau;

}