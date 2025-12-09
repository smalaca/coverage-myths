package com.smalaca.coverage;

import java.math.BigDecimal;

public class ShippingPolicy {
    private static final BigDecimal DOMESTIC_FLAT = new BigDecimal("5.99");
    private static final BigDecimal INTERNATIONAL_FLAT = new BigDecimal("19.99");
    private static final BigDecimal DOMESTIC_FREE_THRESHOLD = new BigDecimal("50.00");
    private static final BigDecimal INTERNATIONAL_FREE_THRESHOLD = new BigDecimal("200.00");

    public BigDecimal shippingCost(String countryCode, BigDecimal taxableAmount) {
        boolean domestic = countryCode != null && countryCode.equalsIgnoreCase("US");
        BigDecimal threshold = domestic ? DOMESTIC_FREE_THRESHOLD : INTERNATIONAL_FREE_THRESHOLD;
        BigDecimal flat = domestic ? DOMESTIC_FLAT : INTERNATIONAL_FLAT;

        // taxableAmount == null -> this is impossible to be true
        if (taxableAmount == null || taxableAmount.compareTo(threshold) >= 0) {
            return BigDecimal.ZERO;
        }

        return flat;
    }
}
