package com.smalaca.coverage;

import java.math.BigDecimal;

public class TaxPolicy {
    BigDecimal taxRate(String countryCode) {
        if (countryCode == null) {
            return BigDecimal.ZERO;
        }
        return switch (countryCode.toUpperCase()) {
            case "US" -> new BigDecimal("0.07");
            case "PL" -> new BigDecimal("0.23");
            case "DE" -> new BigDecimal("0.19");
            default -> new BigDecimal("0.15");
        };
    }
}
