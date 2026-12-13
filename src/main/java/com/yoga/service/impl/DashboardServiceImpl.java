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

    public DashboardServiceImpl(DashboardDao dashboardDao) {
        this.dashboardDao = dashboardDao;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public DashboardStats adminStats() {
        return dashboardDao.getAdminStats();
    }
}
