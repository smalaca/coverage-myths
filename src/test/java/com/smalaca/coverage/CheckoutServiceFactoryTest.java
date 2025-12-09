package com.smalaca.coverage;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutServiceFactoryTest {
    @Test
    void shouldReturnCheckoutService() {
        CheckoutService service = new CheckoutServiceFactory().create();

        assertThat(service).isNotNull();
    }
}
