package com.example.datn_su26.dto;

import java.math.BigDecimal;

public record ChatbotProductSuggestion(
        Integer productId,
        Integer variantId,
        String productName,
        String categoryName,
        String variantSummary,
        BigDecimal price,
        Integer stock,
        String imageUrl,
        String productUrl) {
}
