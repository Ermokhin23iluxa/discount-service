package com.bombino.discount_service;

import java.time.LocalDate;

public interface CouponPolicy {
    boolean isValid(String couponCode, LocalDate orderDate);

    int discountPercent(String couponCode);
}
