package com.example.datn_su26.dto;

import java.util.List;

public record ChatHistoryResponse(
        Integer conversationId,
        List<ChatMessageView> messages) {
}
