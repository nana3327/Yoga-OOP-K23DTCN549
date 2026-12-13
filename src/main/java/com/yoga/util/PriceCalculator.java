package com.yoga.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Quy tắc giá gói đăng ký nhất quán cho các luồng admin và học viên.
 * Spring quản lý lớp dưới dạng bean stateless để các service sử dụng qua constructor injection.
 */
@Component
public final class PriceCalculator {
    /**
     * @param monthlyPrice giá một tháng
     * @param months gói 1, 3, 6 hoặc 12 tháng
     * @return tổng giá sau mức giảm theo gói, làm tròn đến đồng
     */
    public BigDecimal finalPrice(BigDecimal monthlyPrice, int months) {
        if (monthlyPrice == null || monthlyPrice.signum() < 0 || !isSupportedMonths(months)) {
            throw new IllegalArgumentException("Giá hoặc thời hạn gói không hợp lệ.");
        }
        BigDecimal discount = discountPercent(months).movePointLeft(2);
        return monthlyPrice.multiply(BigDecimal.valueOf(months))
                .multiply(BigDecimal.ONE.subtract(discount))
                .setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * Trả về phần trăm giảm kế thừa chính sách gói của source API Laravel.
     *
     * @param months số tháng
     * @return phần trăm giảm
     */
    public BigDecimal discountPercent(int months) {
        return switch (months) {
            case 1 -> BigDecimal.ZERO;
            case 3 -> BigDecimal.valueOf(5);
            case 6 -> BigDecimal.TEN;
            case 12 -> BigDecimal.valueOf(20);
            default -> throw new IllegalArgumentException("Gói học chỉ nhận 1, 3, 6 hoặc 12 tháng.");
        };
    }

    /**
     * Trả về giá trị SupportedMonths được đóng gói trong đối tượng PriceCalculator.
     * @param months giá trị months phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    private boolean isSupportedMonths(int months) {
        return months == 1 || months == 3 || months == 6 || months == 12;
    }
}
