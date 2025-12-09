package com.smalaca.coverage;

import java.math.BigDecimal;
import java.util.List;

public class SubtotalCalculator {
    BigDecimal calculate(List<LineItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(it -> it.unitPrice().multiply(BigDecimal.valueOf(it.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
