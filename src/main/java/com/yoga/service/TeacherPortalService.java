package com.yoga.service;

import com.yoga.dto.TeacherDashboard;

/** Hợp đồng truy xuất dữ liệu giảng dạy của đúng tài khoản giảng viên. */
public interface TeacherPortalService {
    /**
     * Tổng hợp dữ liệu bảng điều khiển của người dùng đã xác thực và chuyển cho tầng hiển thị.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    TeacherDashboard dashboard(String username);
}
