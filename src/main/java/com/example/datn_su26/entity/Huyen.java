package com.example.datn_su26.entity;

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
@Table(name = "huyen")
public class Huyen {
    @Id
    @Column(name = "id_huyen", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tinh")
    private Tinh idTinh;

    @Nationalized
    @Column(name = "ten_huyen", length = 100)
    private String tenHuyen;

    @ColumnDefault("1")
    @Column(name = "trang_thai")
    private Boolean trangThai;

}