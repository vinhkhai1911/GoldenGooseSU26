package com.example.datn_su26.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Nationalized;

@Getter
@Setter
@Entity
@Table(name = "tinh")
public class Tinh {
    @Id
    @Column(name = "id_tinh", nullable = false)
    private Integer id;

    @Nationalized
    @Column(name = "ten_tinh", length = 100)
    private String tenTinh;

    @ColumnDefault("1")
    @Column(name = "trang_thai")
    private Boolean trangThai;

}