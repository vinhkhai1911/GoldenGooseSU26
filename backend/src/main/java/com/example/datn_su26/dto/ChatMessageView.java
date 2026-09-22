package com.example.datn_su26.dto;

import java.time.LocalDateTime;

public record ChatMessageView(
        Integer id,
        String sender,
        String displayName,
        String content,
        LocalDateTime sentAt,
        String status,
        String statusLabel) {
}
