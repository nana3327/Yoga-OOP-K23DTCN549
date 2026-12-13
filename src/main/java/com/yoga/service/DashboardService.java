package com.yoga.service;

import com.yoga.dto.DashboardStats;

/** Hợp đồng nghiệp vụ thống kê dashboard. */
public interface DashboardService {
    /**
     * Thực hiện thao tác adminStats trong phạm vi trách nhiệm của DashboardService.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    DashboardStats adminStats();
}
