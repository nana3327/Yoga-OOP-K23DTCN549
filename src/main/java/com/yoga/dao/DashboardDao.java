package com.yoga.dao;

import com.yoga.dto.DashboardStats;

/** Truy vấn tổng hợp dashboard và báo cáo. */
public interface DashboardDao {
    DashboardStats getAdminStats();
}
