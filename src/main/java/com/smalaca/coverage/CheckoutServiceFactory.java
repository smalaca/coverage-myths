package com.smalaca.coverage;

public class CheckoutServiceFactory {
    public CheckoutService create() {
        return new CheckoutService(new SubtotalCalculator(), new DiscountPolicy(), new TaxPolicy(), new ShippingPolicy());
    }
}
