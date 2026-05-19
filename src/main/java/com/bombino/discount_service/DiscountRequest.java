package com.bombino.discount_service;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DiscountRequest(
        CustomerType customerType,
        BigDecimal orderAmount,
        int loyaltyYears,
        String couponCode,
        LocalDate orderDate
) {
}
