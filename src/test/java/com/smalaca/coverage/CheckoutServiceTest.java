package com.smalaca.coverage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CheckoutServiceTest {
    private final SubtotalCalculator subtotalCalculator = mock(SubtotalCalculator.class);
    private final DiscountPolicy discountPolicy = mock(DiscountPolicy.class);
    private final TaxPolicy taxPolicy = mock(TaxPolicy.class);
    private final ShippingPolicy shippingPolicy = mock(ShippingPolicy.class);

    private final CheckoutService service = new CheckoutService(subtotalCalculator, discountPolicy, taxPolicy, shippingPolicy);

    @ParameterizedTest
    @MethodSource("noItems")
    void returnsZeroWhenNoItems(List<LineItem> items) {
        CheckoutRequest empty = new CheckoutRequest(items, "US", false, null);

        BigDecimal total = service.calculateTotal(empty);

        assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
    }

    public static Stream<List<LineItem>> noItems() {
        return Stream.of(null, List.of());
    }

    @Test
    void calculatesTotalUsingDependencies() {
        List<LineItem> items = List.of(new LineItem("A", 1, new BigDecimal("1.00")));
        CheckoutRequest request = new CheckoutRequest(items, "US", true, "SAVE10");
        when(subtotalCalculator.calculate(items)).thenReturn(new BigDecimal("100.00"));
        when(discountPolicy.discountRate(true, "SAVE10")).thenReturn(new BigDecimal("0.20"));
        when(taxPolicy.taxRate("US")).thenReturn(new BigDecimal("0.07"));
        when(shippingPolicy.shippingCost(eq("US"), any(BigDecimal.class))).thenReturn(new BigDecimal("5.99"));

        BigDecimal total = service.calculateTotal(request);

        assertThat(total).isEqualByComparingTo(new BigDecimal("91.59"));
     }

    @Test
    void resultIsRoundedHalfUpToTwoDecimals() {
        List<LineItem> items = List.of(new LineItem("B", 1, new BigDecimal("1.23")));
        CheckoutRequest request = new CheckoutRequest(items, "PL", false, null);
        when(subtotalCalculator.calculate(items)).thenReturn(new BigDecimal("1.00"));
        when(discountPolicy.discountRate(false, null)).thenReturn(new BigDecimal("0.3333")); // 33.33%
        when(taxPolicy.taxRate("PL")).thenReturn(new BigDecimal("0.199")); // ~19.9%
        when(shippingPolicy.shippingCost(eq("PL"), any(BigDecimal.class))).thenReturn(BigDecimal.ZERO);

        BigDecimal total = service.calculateTotal(request);

        assertThat(total).isEqualByComparingTo(new BigDecimal("0.80"));
    }
}
