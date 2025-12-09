Coverage Myths - a tiny example showing the power of code coverage

This project demonstrates how code coverage helps reveal untested, risky paths.

What it includes:
- Tests written with JUnit 5 and AssertJ.
- A single entry point method (CheckoutService#calculateTotal) orchestrating multiple classes.
- DTOs used as input (CheckoutRequest and LineItem).
- JaCoCo to generate coverage reports.

Domain in brief
We compute final order total:

    total = (subtotal - discount) + tax + shipping

- Subtotal: sum of quantity × unit price.
- Discount: from VIP and coupon code with a 30% cap.
- Tax: depends on country (US/PL/DE specific, others default).
- Shipping: free or flat depending on domestic vs international and a threshold.

All results are rounded to 2 decimals using HALF_UP.

Design
- Entry point: CheckoutService#calculateTotal(CheckoutRequest request)
- Collaborators: SubtotalCalculator, DiscountPolicy, TaxPolicy, ShippingPolicy
- DTOs: CheckoutRequest(List<LineItem> items, String countryCode, boolean vipCustomer, String couponCode) and LineItem(String sku, int quantity, java.math.BigDecimal unitPrice)

Why coverage helps here
- Discount cap branch (VIP + high coupon).
- Free shipping threshold edge (exactly at threshold).
- Country-specific vs default tax.
- Domestic vs international shipping.
- Rounding behavior for tiny amounts.

A coverage report highlights untested branches so you can add missing tests.

How to run
- Run tests: mvn -q test
- Generate coverage report: mvn -q verify

Open target/site/jacoco/index.html in a browser to inspect coverage.