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
public class DatabaseIdentityService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseIdentityService.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseIdentityService(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void keepNextIdentityAfterDeletedId(String tableName, String idColumnName, Integer deletedId) {
        if (deletedId == null || !isSafeIdentifier(tableName) || !isSafeIdentifier(idColumnName) || !isSqlServer()) {
            return;
        }

        try {
            Integer maxId = jdbcTemplate.queryForObject(
                    "select coalesce(max(" + idColumnName + "), 0) from " + tableName,
                    Integer.class);
            int seed = Math.max(maxId == null ? 0 : maxId, deletedId);
            jdbcTemplate.execute("DBCC CHECKIDENT ('" + tableName + "', RESEED, " + seed + ")");
        } catch (DataAccessException exception) {
            LOGGER.warn("Khong the cap nhat identity seed cho bang {}.", tableName, exception);
        }
    }

    private boolean isSafeIdentifier(String value) {
        return value != null && value.matches("[A-Za-z0-9_]+");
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
