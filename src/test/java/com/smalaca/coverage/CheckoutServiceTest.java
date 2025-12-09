package com.smalaca.coverage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutServiceTest {
    private final CheckoutService service = new CheckoutServiceFactory().create();

    @Test
    @DisplayName("No Country Code give")
    void noCountryCode() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(
                        new LineItem("A", 1, new BigDecimal("20.00")),
                        new LineItem("B", 2, new BigDecimal("10.00"))
                ),
                null,
                false,
                null
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("59.99");
    }

    @ParameterizedTest
    @MethodSource("noItemsProvider")
    @DisplayName("No Items give")
    void noItems(List<LineItem> items) {
        CheckoutRequest req = new CheckoutRequest(
                items,
                null,
                false,
                null
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("19.99");
    }

    public static Stream<List<LineItem>> noItemsProvider() {
        return Stream.of(List.of(), null);
    }

    @ParameterizedTest
    @EmptySource
    @NullSource
    @DisplayName("Domestic order without discounts pays shipping and 7% tax")
    void noDiscountDomestic(String countryCode) {
        CheckoutRequest req = new CheckoutRequest(
                List.of(
                        new LineItem("A", 1, new BigDecimal("20.00")),
                        new LineItem("B", 2, new BigDecimal("10.00"))
                ),
                "US",
                false,
                countryCode
        );

        BigDecimal total = service.calculateTotal(req);

        // subtotal = 20 + 2*10 = 40; no discount; tax 7% = 2.80; shipping 5.99; total = 48.79
        assertThat(total).isEqualByComparingTo("48.79");
    }

    @Test
    @DisplayName("VIP with BLACKFRIDAY coupon is capped at 30% discount")
    void vipWithBlackFridayCapped() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 3, new BigDecimal("50.00"))), // subtotal 150
                "US",
                true,
                "BLACKFRIDAY"
        );

        BigDecimal total = service.calculateTotal(req);

        // rate would be 10% + 30% = 40% but capped at 30%.
        // discount = 45.00; taxable = 105.00; tax 7% = 7.35; shipping free (>= 50). total = 112.35
        assertThat(total).isEqualByComparingTo("112.35");
    }

    @Test
    @DisplayName("VIP with BLACKFRIDAY coupon from Germany")
    void vipWithBlackFridayFromGermany() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 3, new BigDecimal("50.00"))), // subtotal 150
                "DE",
                true,
                "BLACKFRIDAY"
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("144.94");
    }

    @Test
    @DisplayName("Domestic free shipping threshold edge (exactly 50) gets free shipping")
    void domesticFreeShippingEdge() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 1, new BigDecimal("50.00"))), // subtotal 50
                "US",
                false,
                null
        );

        BigDecimal total = service.calculateTotal(req);

        // no discount; taxable 50; tax 3.50; shipping free; total = 53.50
        assertThat(total).isEqualByComparingTo("53.50");
    }

    @Test
    @DisplayName("International order uses default 15% tax and international shipping")
    void internationalWithDefaultTax() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 2, new BigDecimal("30.00"))), // subtotal 60
                "ES", // not explicitly configured, so default 15%
                false,
                "SAVE10" // 10% discount
        );

        BigDecimal total = service.calculateTotal(req);

        // discount 10% of 60 = 6; taxable 54; tax 15% = 8.10; shipping 19.99 (threshold 200 not reached); total = 82.09
        assertThat(total).isEqualByComparingTo("82.09");
    }

    @Test
    @DisplayName("Rounding is HALF_UP to 2 decimals")
    void roundingHalfUp() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 1, new BigDecimal("0.05"))), // subtotal 0.05
                "PL", // 23% tax
                true,
                null // VIP 10% discount
        );

        BigDecimal total = service.calculateTotal(req);

        // subtotal 0.05, discount 0.005 -> taxable 0.045, tax 0.01035, shipping 0 (threshold is 50 and taxable < 50 so shipping 5.99 domestic? country PL so international -> 19.99)
        // Let's recompute carefully: country is PL, so shipping international 19.99 because taxable < 200 threshold.
        // taxable 0.045, tax 23% = 0.01035 -> total = 0.045 + 0.01035 + 19.99 = 20.04535 -> HALF_UP to 20.05
        assertThat(total).isEqualByComparingTo("20.05");
    }
}
