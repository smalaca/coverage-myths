package com.smalaca.coverage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class SubtotalCalculatorTest {
    private final SubtotalCalculator calculator = new SubtotalCalculator();

    @ParameterizedTest
    @MethodSource("noItems")
    void shouldReturnZeroForNoItems(List<LineItem> items) {
        BigDecimal actual = calculator.calculate(items);

        assertThat(actual).isEqualByComparingTo(BigDecimal.ZERO);
    }

    public static Stream<List<LineItem>> noItems() {
        return Stream.of(null, List.of());
    }

    @Test
    void shouldSumQuantityTimesUnitPrice() {
        List<LineItem> items = List.of(
                new LineItem("SKU1", 2, new BigDecimal("10.00")),
                new LineItem("SKU2", 3, new BigDecimal("1.50"))
        );

        BigDecimal result = calculator.calculate(items);

        assertThat(result).isEqualByComparingTo(new BigDecimal("24.50"));
    }
}
