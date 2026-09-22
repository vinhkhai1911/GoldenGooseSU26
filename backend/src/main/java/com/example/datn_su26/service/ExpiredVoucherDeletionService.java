package com.example.datn_su26.service;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Removes an expired voucher while preserving the invoice's saved monetary totals. */
@Service
public class ExpiredVoucherDeletionService {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    public ExpiredVoucherDeletionService(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Transactional
    public void delete(Integer voucherId) {
        jdbcTemplate.update("UPDATE hoa_don SET id_ma_giam_gia = NULL WHERE id_ma_giam_gia = ?", voucherId);
        jdbcTemplate.update("DELETE FROM lich_su_su_dung_ma_giam_gia WHERE id_ma_giam_gia = ?", voucherId);
        jdbcTemplate.update("DELETE FROM ma_giam_gia_san_pham_chi_tiet WHERE id_ma_giam_gia = ?", voucherId);
        if (tableExists("ma_giam_gia_san_pham")) {
            jdbcTemplate.update("DELETE FROM ma_giam_gia_san_pham WHERE id_ma_giam_gia = ?", voucherId);
        }
        if (tableExists("ma_giam_gia_khach_hang")) {
            jdbcTemplate.update("DELETE FROM ma_giam_gia_khach_hang WHERE id_ma_giam_gia = ?", voucherId);
        }
        jdbcTemplate.update("DELETE FROM ma_giam_gia WHERE id_ma_giam_gia = ?", voucherId);
    }

    private boolean tableExists(String tableName) {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            return hasTable(metadata, tableName) || hasTable(metadata, tableName.toUpperCase());
        } catch (Exception exception) {
            throw new IllegalStateException("Không thể kiểm tra bảng liên kết mã giảm giá.", exception);
        }
    }

    private boolean hasTable(DatabaseMetaData metadata, String tableName) throws Exception {
        try (ResultSet tables = metadata.getTables(null, null, tableName, new String[]{"TABLE"})) {
            return tables.next();
        }
    }
}
