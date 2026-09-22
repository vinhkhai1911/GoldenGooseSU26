IF OBJECT_ID('dbo.dot_giam_gia_san_pham_chi_tiet', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.dot_giam_gia_san_pham_chi_tiet (
        id_dot_giam_gia INT NOT NULL,
        id_spct INT NOT NULL,
        CONSTRAINT pk_dot_giam_gia_san_pham_chi_tiet PRIMARY KEY (id_dot_giam_gia, id_spct),
        CONSTRAINT fk_dggspct_dot_giam_gia FOREIGN KEY (id_dot_giam_gia)
            REFERENCES dbo.dot_giam_gia(id_dot_giam_gia),
        CONSTRAINT fk_dggspct_san_pham_chi_tiet FOREIGN KEY (id_spct)
            REFERENCES dbo.san_pham_chi_tiet(id_spct)
    );
END
GO
