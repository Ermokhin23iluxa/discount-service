package com.bombino.discount_service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.util.Objects;

public class DiscountCalculator {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final CouponPolicy couponPolicy;

    public DiscountCalculator(CouponPolicy couponPolicy) {
        this.couponPolicy = couponPolicy;
    }

    public DiscountResult calculate(DiscountRequest request) {
        validate(request);

        int percent = basePercent(request.customerType());
        String reason = request.customerType().name().toLowerCase();

        if (request.loyaltyYears() >= 5) {
            percent += 5;
            reason += "+loyalty";
        }

        if (isWeekend(request)) {
            percent += 3;
            reason += "+weekend";
        }

        if (hasValidCoupon(request)) {
            percent += couponPolicy.discountPercent(request.couponCode().trim());
            reason += "+coupon";
        }

        percent = Math.min(percent, 40);
        BigDecimal discountAmount = request.orderAmount()
                .multiply(BigDecimal.valueOf(percent))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal finalAmount = request.orderAmount().subtract(discountAmount);

        return new DiscountResult(
                request.orderAmount(),
                discountAmount,
                finalAmount,
                percent,
                reason
        );
    }

    public boolean isEligibleForFreeShipping(DiscountRequest request) {
        validate(request);
        return request.orderAmount().compareTo(BigDecimal.valueOf(1500)) >= 0
                || request.customerType() == CustomerType.VIP
                || request.customerType() == CustomerType.EMPLOYEE;
    }

    public int basePercent(CustomerType customerType) {
        return switch (Objects.requireNonNull(customerType, "Customer type is required")) {
            case REGULAR -> 2;
            case VIP -> 10;
            case EMPLOYEE -> 15;
            case GUEST -> 0;
        };
    }

    private boolean hasValidCoupon(DiscountRequest request) {
        return request.couponCode() != null
                && !request.couponCode().isBlank()
                && couponPolicy.isValid(request.couponCode().trim(), request.orderDate());
    }

    private boolean isWeekend(DiscountRequest request) {
        DayOfWeek day = request.orderDate().getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    private void validate(DiscountRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (request.customerType() == null) {
            throw new IllegalArgumentException("Customer type is required");
        }
        if (request.orderAmount() == null || request.orderAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Order amount must be positive or zero");
        }
        if (request.loyaltyYears() < 0) {
            throw new IllegalArgumentException("Loyalty years must not be negative");
        }
        if (request.orderDate() == null) {
            throw new IllegalArgumentException("Order date is required");
        }
    }
}
