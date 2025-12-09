package com.smalaca.coverage;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutRequestTest {
    @Test
    void shouldCreateCheckoutRequest() {
        List<LineItem> items = List.of(new LineItem("X", 1, new BigDecimal("1.00")));

        CheckoutRequest actual = new CheckoutRequest(items, "US", true, "SAVE10");

        assertThat(actual.items()).isEqualTo(items);
        assertThat(actual.countryCode()).isEqualTo("US");
        assertThat(actual.vipCustomer()).isTrue();
        assertThat(actual.couponCode()).isEqualTo("SAVE10");
    }
}