package com.yoga.dao;

import com.yoga.dto.DashboardStats;

/** Truy vấn tổng hợp dashboard và báo cáo. */
public interface DashboardDao {
    /**
     * Trả về giá trị AdminStats được đóng gói trong đối tượng DashboardDao.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    DashboardStats getAdminStats();
}
