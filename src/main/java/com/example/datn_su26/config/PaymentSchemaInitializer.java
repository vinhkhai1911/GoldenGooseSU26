package com.example.datn_su26.config;

import com.example.datn_su26.util.ThanhToanOptions;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public PaymentSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureSchema();
    }

    public void ensureSchema() {
        if (!isSqlServer()) {
            return;
        }

        addColumnIfMissing("phuong_thuc_thanh_toan", "NVARCHAR(30) NULL");
        addColumnIfMissing("trang_thai_thanh_toan", "NVARCHAR(30) NULL");
        addColumnIfMissing("ma_thanh_toan", "NVARCHAR(80) NULL");
        seedDefaultPaymentValues();
        seedPaymentMethods();
    }

    private void addColumnIfMissing(String columnName, String columnDefinition) {
        try {
            jdbcTemplate.execute("""
                    IF COL_LENGTH('hoa_don', '%s') IS NULL
                    BEGIN
                        ALTER TABLE hoa_don ADD %s %s;
                    END
                    """.formatted(columnName, columnName, columnDefinition));
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them cot {} vao bang hoa_don.", columnName, exception);
        }
    }

    private void seedDefaultPaymentValues() {
        try {
            jdbcTemplate.update("""
                    UPDATE hoa_don
                    SET phuong_thuc_thanh_toan = ?
                    WHERE phuong_thuc_thanh_toan IS NULL
                    """, ThanhToanOptions.CASH);
            jdbcTemplate.update("""
                    UPDATE hoa_don
                    SET trang_thai_thanh_toan = ?
                    WHERE trang_thai_thanh_toan IS NULL
                    """, ThanhToanOptions.UNPAID);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the cap nhat gia tri thanh toan mac dinh cho hoa_don.", exception);
        }
    }

    private void seedPaymentMethods() {
        try {
            jdbcTemplate.update("""
                    IF OBJECT_ID('pt_thanh_toan', 'U') IS NOT NULL
                       AND NOT EXISTS (SELECT 1 FROM pt_thanh_toan WHERE ten_pttt = N'Trả bằng tiền mặt')
                    BEGIN
                        INSERT INTO pt_thanh_toan(ten_pttt, trang_thai) VALUES (N'Trả bằng tiền mặt', 1);
                    END
                    """);
            jdbcTemplate.update("""
                    IF OBJECT_ID('pt_thanh_toan', 'U') IS NOT NULL
                       AND NOT EXISTS (SELECT 1 FROM pt_thanh_toan WHERE ten_pttt = N'Quét mã QR')
                    BEGIN
                        INSERT INTO pt_thanh_toan(ten_pttt, trang_thai) VALUES (N'Quét mã QR', 1);
                    END
                    """);
            jdbcTemplate.update("""
                    IF OBJECT_ID('pt_thanh_toan', 'U') IS NOT NULL
                    BEGIN
                        UPDATE pt_thanh_toan
                        SET trang_thai = 0
                        WHERE ten_pttt IN (N'VNPay', N'MoMo');
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the them du lieu phuong thuc thanh toan mau.", exception);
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
