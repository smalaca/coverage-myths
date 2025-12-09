package com.smalaca.coverage;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CheckoutService {
    private final SubtotalCalculator subtotalCalculator;
    private final DiscountPolicy discountPolicy;
    private final TaxPolicy taxPolicy;
    private final ShippingPolicy shippingPolicy;

    CheckoutService(
            SubtotalCalculator subtotalCalculator, DiscountPolicy discountPolicy, TaxPolicy taxPolicy, ShippingPolicy shippingPolicy) {
        this.subtotalCalculator = subtotalCalculator;
        this.discountPolicy = discountPolicy;
        this.taxPolicy = taxPolicy;
        this.shippingPolicy = shippingPolicy;
    }

    /**
     * Calculates the final total: (subtotal - discount) + tax + shipping.
     * All values are rounded to 2 decimals using HALF_UP.
     */
    public BigDecimal calculateTotal(CheckoutRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal subtotal = subtotalCalculator.calculate(request.items());
        BigDecimal discountRate = discountPolicy.discountRate(request.vipCustomer(), request.couponCode());
        BigDecimal discount = subtotal.multiply(discountRate);
        BigDecimal taxable = subtotal.subtract(discount);

        BigDecimal tax = taxPolicy.taxRate(request.countryCode()).multiply(taxable);
        BigDecimal shipping = shippingPolicy.shippingCost(request.countryCode(), taxable);

        BigDecimal total = taxable.add(tax).add(shipping);
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
