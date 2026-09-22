package com.example.datn_su26.config;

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
public class ChatSchemaInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatSchemaInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public ChatSchemaInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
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
        try {
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chat_conversation', 'U') IS NULL
                    BEGIN
                        CREATE TABLE chat_conversation (
                            id_chat_conversation INT IDENTITY(1,1) PRIMARY KEY,
                            id_nguoi_dung INT NULL,
                            assigned_agent_id INT NULL,
                            client_key NVARCHAR(64) NULL,
                            tieu_de NVARCHAR(150) NULL,
                            loai_cuoc_chat NVARCHAR(20) NULL,
                            ngay_tao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
                            ngay_cap_nhat DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
                            CONSTRAINT fk_chat_conversation_nguoi_dung
                                FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id_nguoi_dung),
                            CONSTRAINT fk_chat_conversation_assigned_agent
                                FOREIGN KEY (assigned_agent_id) REFERENCES nguoi_dung(id_nguoi_dung)
                        );
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chat_conversation', 'U') IS NOT NULL
                        AND COL_LENGTH('chat_conversation', 'assigned_agent_id') IS NULL
                    BEGIN
                        ALTER TABLE chat_conversation ADD assigned_agent_id INT NULL;
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chat_conversation', 'U') IS NOT NULL
                        AND COL_LENGTH('chat_conversation', 'assigned_agent_id') IS NOT NULL
                        AND OBJECT_ID('fk_chat_conversation_assigned_agent', 'F') IS NULL
                    BEGIN
                        ALTER TABLE chat_conversation
                            ADD CONSTRAINT fk_chat_conversation_assigned_agent
                            FOREIGN KEY (assigned_agent_id) REFERENCES nguoi_dung(id_nguoi_dung);
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chat_conversation', 'U') IS NOT NULL
                        AND COL_LENGTH('chat_conversation', 'loai_cuoc_chat') IS NULL
                    BEGIN
                        ALTER TABLE chat_conversation ADD loai_cuoc_chat NVARCHAR(20) NULL;
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chat_message', 'U') IS NULL
                    BEGIN
                        CREATE TABLE chat_message (
                            id_chat_message INT IDENTITY(1,1) PRIMARY KEY,
                            id_chat_conversation INT NOT NULL,
                            nguoi_gui NVARCHAR(30) NOT NULL,
                            ten_nguoi_gui NVARCHAR(150) NULL,
                            noi_dung NVARCHAR(1000) NOT NULL,
                            trang_thai NVARCHAR(20) NOT NULL DEFAULT N'DA_GUI',
                            ngay_gui DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
                            CONSTRAINT fk_chat_message_conversation
                                FOREIGN KEY (id_chat_conversation) REFERENCES chat_conversation(id_chat_conversation)
                        );
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chat_message', 'U') IS NOT NULL
                        AND COL_LENGTH('chat_message', 'trang_thai') IS NULL
                    BEGIN
                        ALTER TABLE chat_message
                            ADD trang_thai NVARCHAR(20) NOT NULL
                                CONSTRAINT df_chat_message_trang_thai DEFAULT N'DA_GUI';
                    END
                    """);
            jdbcTemplate.execute("""
                    IF OBJECT_ID('chat_message', 'U') IS NOT NULL
                        AND COL_LENGTH('chat_message', 'ten_nguoi_gui') IS NULL
                    BEGIN
                        ALTER TABLE chat_message ADD ten_nguoi_gui NVARCHAR(150) NULL;
                    END
                    """);
        } catch (RuntimeException exception) {
            LOGGER.warn("Khong the khoi tao bang chat.", exception);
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
