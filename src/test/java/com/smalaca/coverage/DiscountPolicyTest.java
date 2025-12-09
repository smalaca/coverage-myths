package com.smalaca.coverage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DiscountPolicyTest {
    private static final boolean NOT_VIP = false;
    private static final boolean VIP = true;
    private static final String NO_COUPON_CODE = null;

    private final DiscountPolicy policy = new DiscountPolicy();

    @ParameterizedTest
    @NullSource
    @EmptySource
    void shouldReturnZeroWhenNoVipAndNoCoupon(String couponCode) {
        BigDecimal actual = policy.discountRate(NOT_VIP, couponCode);

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldGives10PercentForVipWithNoCoupon() {
        BigDecimal actual = policy.discountRate(VIP, NO_COUPON_CODE);

        assertThat(actual).isEqualByComparingTo(new BigDecimal("0.10"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"SAVE10", "save10"})
    void shouldGives10PercentForSave10CouponOnly(String couponCode) {
        BigDecimal actual = policy.discountRate(NOT_VIP, couponCode);

        assertThat(actual).isEqualByComparingTo(new BigDecimal("0.10"));
    }

    @Test
    void shouldGives30PercentForBlackFridayCouponOnly() {
        BigDecimal actual = policy.discountRate(NOT_VIP, "BLACKFRIDAY");

        assertThat(actual).isEqualByComparingTo(new BigDecimal("0.30"));
    }

    @Test
    void shouldCapsAt30PercentForVipPlusSave10() {
        BigDecimal actual = policy.discountRate(VIP, "SAVE10");

        assertThat(actual).isEqualByComparingTo(new BigDecimal("0.20"));
    }

    @Test
    void shouldCapsAt30PercentForVipPlusBlackFriday() {
        BigDecimal actual = policy.discountRate(VIP, "BLACKFRIDAY");

        assertThat(actual).isEqualByComparingTo(new BigDecimal("0.30"));
    }
}
