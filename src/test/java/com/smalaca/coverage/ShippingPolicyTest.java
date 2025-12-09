package com.smalaca.coverage;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ShippingPolicyTest {
    private static final String NO_COUNTRY_CODE = null;
    private final ShippingPolicy policy = new ShippingPolicy();

    @Test
    void shouldPayFlatWhenNoCountryCode() {
        BigDecimal actual = policy.shippingCost(NO_COUNTRY_CODE, new BigDecimal("49.99"));

        assertThat(actual).isEqualByComparingTo(new BigDecimal("19.99"));
    }

    @Test
    void shouldPayFlatWhenDomesticBelowThreshold() {
        BigDecimal actual = policy.shippingCost("US", new BigDecimal("49.99"));

        assertThat(actual).isEqualByComparingTo(new BigDecimal("5.99"));
    }

    @Test
    void shouldBeFreeWhenDomesticAtThreshold() {
        BigDecimal actual = policy.shippingCost("US", new BigDecimal("50.00"));

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldBeFreeWhenDomesticAboveThreshold() {
        BigDecimal actual = policy.shippingCost("US", new BigDecimal("120.00"));

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldPayFlatWhenInternationalBelowThreshold() {
        BigDecimal actual = policy.shippingCost("PL", new BigDecimal("199.99"));

        assertThat(actual).isEqualByComparingTo(new BigDecimal("19.99"));
    }

    @Test
    void shouldBeFreeWhenInternationalAtThreshold() {
        BigDecimal actual = policy.shippingCost("PL", new BigDecimal("200.00"));

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldBeFreeWhenInternationalAboveThreshold() {
        BigDecimal actual = policy.shippingCost("DE", new BigDecimal("500.00"));

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldBeFreeWhenNoTaxableAmount() {
        BigDecimal actual = policy.shippingCost("US", null);

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
