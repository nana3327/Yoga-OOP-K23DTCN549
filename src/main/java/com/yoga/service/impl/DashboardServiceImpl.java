package com.yoga.service.impl;

import com.yoga.dao.DashboardDao;
import com.yoga.dto.DashboardStats;
import com.yoga.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Triển khai truy vấn dashboard chỉ đọc. */
@Service
public class DashboardServiceImpl implements DashboardService {
    private final DashboardDao dashboardDao;

    /**
     * Khởi tạo DashboardServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param dashboardDao giá trị dashboardDao phục vụ thao tác
     */
    public DashboardServiceImpl(DashboardDao dashboardDao) {
        this.dashboardDao = dashboardDao;
    }

    /**
     * Thực hiện thao tác adminStats trong phạm vi trách nhiệm của DashboardServiceImpl.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public DashboardStats adminStats() {
        return dashboardDao.getAdminStats();
    }
}
