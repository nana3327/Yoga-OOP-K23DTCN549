package com.yoga.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Kiểm thử đơn vị quy tắc tính học phí và mức giảm theo thời hạn gói tập.
 * Thuộc module đăng ký lớp, bảo vệ các quy tắc được {@link PriceCalculator} triển khai.
 */
class PriceCalculatorTest {
    private final PriceCalculator calculator = new PriceCalculator();

    /**
     * Thực hiện thao tác appliesConfiguredDiscountToThreeMonthPackage trong phạm vi trách nhiệm của PriceCalculatorTest.
     */
    @Test
    void appliesConfiguredDiscountToThreeMonthPackage() {
        assertEquals(new BigDecimal("1282500"),
                calculator.finalPrice(new BigDecimal("450000"), 3));
    }

    /**
     * Thực hiện thao tác rejectsUnsupportedPackageDuration trong phạm vi trách nhiệm của PriceCalculatorTest.
     */
    @Test
    void rejectsUnsupportedPackageDuration() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.finalPrice(new BigDecimal("450000"), 2));
    }
}
