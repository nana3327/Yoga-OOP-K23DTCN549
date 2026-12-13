package com.yoga.service;

import com.yoga.dto.TeacherDashboard;

/** Hợp đồng truy xuất dữ liệu giảng dạy của đúng tài khoản giảng viên. */
public interface TeacherPortalService {
    TeacherDashboard dashboard(String username);
}
