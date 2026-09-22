-- Chạy một lần trên database GoldenGooseSU26 hiện có.
-- Tạo liên kết nhiều hãng / nhiều kiểu dáng và sao chép dữ liệu cũ vào liên kết mới.

IF OBJECT_ID(N'dbo.san_pham_hang', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.san_pham_hang (
        id_san_pham INT NOT NULL,
        id_hang INT NOT NULL,
        CONSTRAINT PK_san_pham_hang PRIMARY KEY (id_san_pham, id_hang),
        CONSTRAINT FK_spdm_san_pham FOREIGN KEY (id_san_pham) REFERENCES dbo.san_pham(id_san_pham),
        CONSTRAINT FK_spdm_hang FOREIGN KEY (id_hang) REFERENCES dbo.hang(id_hang)
    );
END;
GO

IF OBJECT_ID(N'dbo.san_pham_kieu_dang', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.san_pham_kieu_dang (
        id_san_pham INT NOT NULL,
        id_kieu_dang INT NOT NULL,
        CONSTRAINT PK_san_pham_kieu_dang PRIMARY KEY (id_san_pham, id_kieu_dang),
        CONSTRAINT FK_spkd_san_pham FOREIGN KEY (id_san_pham) REFERENCES dbo.san_pham(id_san_pham),
        CONSTRAINT FK_spkd_kieu_dang FOREIGN KEY (id_kieu_dang) REFERENCES dbo.kieu_dang(id_kieu_dang)
    );
END;
GO

INSERT INTO dbo.san_pham_hang (id_san_pham, id_hang)
SELECT sp.id_san_pham, sp.id_hang
FROM dbo.san_pham sp
WHERE sp.id_hang IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM dbo.san_pham_hang x
      WHERE x.id_san_pham = sp.id_san_pham AND x.id_hang = sp.id_hang
  );
GO

INSERT INTO dbo.san_pham_kieu_dang (id_san_pham, id_kieu_dang)
SELECT sp.id_san_pham, sp.id_kieu_dang
FROM dbo.san_pham sp
WHERE sp.id_kieu_dang IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM dbo.san_pham_kieu_dang x
      WHERE x.id_san_pham = sp.id_san_pham AND x.id_kieu_dang = sp.id_kieu_dang
  );
GO
