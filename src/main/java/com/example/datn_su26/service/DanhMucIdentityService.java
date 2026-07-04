package com.example.datn_su26.service;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class DanhMucIdentityService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DanhMucIdentityService.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DanhMucIdentityService(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void keepNextIdentityAfterDeletedId(Integer deletedId) {
        if (deletedId == null || !isSqlServer()) {
            return;
        }

        try {
            Integer maxId = jdbcTemplate.queryForObject(
                    "select coalesce(max(id_danh_muc), 0) from danh_muc",
                    Integer.class);
            int seed = Math.max(maxId == null ? 0 : maxId, deletedId);
            jdbcTemplate.execute("DBCC CHECKIDENT ('danh_muc', RESEED, " + seed + ")");
        } catch (DataAccessException exception) {
            LOGGER.warn("Khong the cap nhat identity seed cho bang danh_muc.", exception);
        }
    }

    private boolean isSqlServer() {
        try (Connection connection = dataSource.getConnection()) {
            String productName = connection.getMetaData().getDatabaseProductName();
            return productName != null && productName.toLowerCase().contains("sql server");
        } catch (SQLException exception) {
            LOGGER.warn("Khong the xac dinh loai database.", exception);
            return false;
        }
    }
}
