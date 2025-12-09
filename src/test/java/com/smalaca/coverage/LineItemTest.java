package com.smalaca.coverage;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class LineItemTest {
    @Test
    void shouldCreateLineItem() {
        LineItem actual = new LineItem("ABC", 3, new BigDecimal("2.50"));

        assertThat(actual.sku()).isEqualTo("ABC");
        assertThat(actual.quantity()).isEqualTo(3);
        assertThat(actual.unitPrice()).isEqualByComparingTo(new BigDecimal("2.50"));
    }
}
