This project demonstrates how code coverage helps reveal untested, risky paths.

### Domain in brief
We compute final order total:

    total = (subtotal - discount) + tax + shipping

- Subtotal: sum of quantity × unit price.
- Discount: from VIP and coupon code with a 30% cap.
- Tax: depends on country (US/PL/DE specific, others default).
- Shipping: free or flat depending on domestic vs international and a threshold.

All results are rounded to 2 decimals using HALF_UP.

### How to run
- Run tests: mvn -q test
- Generate coverage report: mvn -q verify

Open target/site/jacoco/index.html in a browser to inspect coverage.


### Information
- coverage should be treated as info
    - you may add more tests once you're done with the coverage

- mockito style:
    - it hides information and can lead to generating unnecessary code:
        - impossible scenarios in classes
        - additional, but not needed checks
        - etc.
    - may hide issues caused by the change e.g. TaxPolicy – throw exception instead of returning 0
    - it means we will have to write more tests
    - it means we will create tests for classes like DTOs, events, etc.