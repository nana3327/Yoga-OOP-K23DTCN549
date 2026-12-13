package com.yoga.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PriceCalculatorTest {
    private final PriceCalculator calculator = new PriceCalculator();

    @Test
    void appliesConfiguredDiscountToThreeMonthPackage() {
        assertEquals(new BigDecimal("1282500"),
                calculator.finalPrice(new BigDecimal("450000"), 3));
    }

    @Test
    void rejectsUnsupportedPackageDuration() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.finalPrice(new BigDecimal("450000"), 2));
    }
}
