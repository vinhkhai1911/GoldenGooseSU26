package com.example.datn_su26.dto;

import java.util.List;

public record ChatbotRecommendationResponse(
        String message,
        List<ChatbotProductSuggestion> suggestions,
        List<ChatMessageView> history) {

    public ChatbotRecommendationResponse(String message, List<ChatbotProductSuggestion> suggestions) {
        this(message, suggestions, List.of());
    }
}
