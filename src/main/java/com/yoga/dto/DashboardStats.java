package com.yoga.dto;

/** Số liệu tổng hợp truy vấn trực tiếp từ các bảng nghiệp vụ. */
public record DashboardStats(long activeCustomers, long activeTeachers, long activeClasses,
                             long pendingRegistrations) {
}
