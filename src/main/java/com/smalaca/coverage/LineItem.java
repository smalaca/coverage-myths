package com.smalaca.coverage;

import java.math.BigDecimal;

public record LineItem(String sku, int quantity, BigDecimal unitPrice) {
}
