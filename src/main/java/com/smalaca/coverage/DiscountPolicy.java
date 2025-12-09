package com.smalaca.coverage;

import java.math.BigDecimal;

public class DiscountPolicy {
    private static final BigDecimal VIP_DISCOUNT = new BigDecimal("0.10");
    private static final BigDecimal SAVE10_DISCOUNT = new BigDecimal("0.10");
    private static final BigDecimal BLACK_FRIDAY_DISCOUNT = new BigDecimal("0.30");
    private static final BigDecimal MAX_DISCOUNT = new BigDecimal("0.30");

    public BigDecimal discountRate(boolean vip, String couponCode) {
        BigDecimal rate = BigDecimal.ZERO;
        if (vip) {
            rate = rate.add(VIP_DISCOUNT);
        }

        if (couponCode != null && !couponCode.isBlank()) {
            switch (couponCode.toUpperCase()) {
                case "SAVE10" -> rate = rate.add(SAVE10_DISCOUNT);
                case "BLACKFRIDAY" -> rate = rate.add(BLACK_FRIDAY_DISCOUNT);
            }
        }

        if (rate.compareTo(MAX_DISCOUNT) > 0) {
            return MAX_DISCOUNT;
        }

        return rate;
    }
}
