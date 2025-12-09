package com.smalaca.coverage;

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
    private static final String NO_COUNTRY_CODE = null;
    private static final boolean NOT_VIP_CUSTOMER = false;
    private static final boolean VIP_CUSTOMER = true;
    private static final String NO_COUPON_CODE = null;

    private final CheckoutService service = new CheckoutServiceFactory().create();

    @Test
    void shouldCalculateTotalWithoutCountryCode() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(
                        new LineItem("A", 1, new BigDecimal("20.00")),
                        new LineItem("B", 2, new BigDecimal("10.00"))
                ),
                NO_COUNTRY_CODE,
                NOT_VIP_CUSTOMER,
                NO_COUPON_CODE
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("59.99");
    }

    @ParameterizedTest
    @MethodSource("noItems")
    void shouldCalculateTotalWithoutItems(List<LineItem> items) {
        CheckoutRequest req = new CheckoutRequest(
                items,
                NO_COUNTRY_CODE,
                NOT_VIP_CUSTOMER,
                NO_COUPON_CODE
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("0");
    }

    public static Stream<List<LineItem>> noItems() {
        return Stream.of(List.of(), null);
    }

    @ParameterizedTest
    @EmptySource
    @NullSource
    void shouldCalculateTotalWithNoDiscountDomestic(String countryCode) {
        CheckoutRequest req = new CheckoutRequest(
                List.of(
                        new LineItem("A", 1, new BigDecimal("20.00")),
                        new LineItem("B", 2, new BigDecimal("10.00"))
                ),
                "US",
                NOT_VIP_CUSTOMER,
                countryCode
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("48.79");
    }

    @Test
    void shouldCalculateTotalForVipWithBlackFridayCapped() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 3, new BigDecimal("50.00"))),
                "US",
                VIP_CUSTOMER,
                "BLACKFRIDAY"
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("112.35");
    }

    @Test
    void shouldCalculateTotalForVipWithBlackFridayFromGermany() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 3, new BigDecimal("50.00"))),
                "DE",
                VIP_CUSTOMER,
                "BLACKFRIDAY"
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("144.94");
    }

    @Test
    void shouldCalculateTotalForDomesticFreeShippingEdge() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 1, new BigDecimal("50.00"))),
                "US",
                NOT_VIP_CUSTOMER,
                NO_COUPON_CODE
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("53.50");
    }

    @Test
    void shouldCalculateTotalForInternationalWithDefaultTax() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 2, new BigDecimal("30.00"))),
                "ES",
                NOT_VIP_CUSTOMER,
                "SAVE10"
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("82.09");
    }

    @Test
    void shouldCalculateTotalRoundingHalfUp() {
        CheckoutRequest req = new CheckoutRequest(
                List.of(new LineItem("A", 1, new BigDecimal("0.05"))),
                "PL",
                VIP_CUSTOMER,
                NO_COUPON_CODE
        );

        BigDecimal total = service.calculateTotal(req);

        assertThat(total).isEqualByComparingTo("20.05");
    }
}
