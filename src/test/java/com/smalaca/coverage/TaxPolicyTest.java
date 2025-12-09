package com.smalaca.coverage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class TaxPolicyTest {
    private final TaxPolicy policy = new TaxPolicy();

    @Test
    void shouldReturnZeroForNullCountry() {
        BigDecimal actual = policy.taxRate(null);

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldReturnDefaultRateForCountry() {
        BigDecimal actual = policy.taxRate("FR");

        assertThat(actual).isEqualByComparingTo(new BigDecimal("0.15"));;
    }

    @ParameterizedTest
    @MethodSource("rates")
    void shouldReturnCountrySpecificRates(String country, BigDecimal expected) {
        BigDecimal actual = policy.taxRate(country);

        assertThat(actual).isEqualByComparingTo(expected);
    }

    public static Stream<Arguments> rates() {
        return Stream.of(
                Arguments.of("US", new BigDecimal("0.07")),
                Arguments.of("pl", new BigDecimal("0.23")),
                Arguments.of("DE", new BigDecimal("0.19"))
        );
    }
}
