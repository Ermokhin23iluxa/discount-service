package com.bombino.discount_service;

import java.math.BigDecimal;

public record DiscountResult(
        BigDecimal originalAmount,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        int discountPercent,
        String reason
) {
}
