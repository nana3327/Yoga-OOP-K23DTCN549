package com.yoga.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Dữ liệu join đăng ký, lớp và học viên cho bảng quản trị/client. */
public record RegistrationSummary(long id, String customerName, String className, int packageMonths,
                                  BigDecimal finalPrice, String status, LocalDateTime createdAt) {
}
