package com.smalaca.coverage;

import java.util.List;

public record CheckoutRequest(List<LineItem> items, String countryCode, boolean vipCustomer, String couponCode) {
}
