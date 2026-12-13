package com.yoga.dao.impl;

import com.yoga.dao.DashboardDao;
import com.yoga.dto.DashboardStats;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Cung cấp thẻ thống kê bằng một câu SQL tổng hợp để tránh N+1. */
@Repository
public class JdbcDashboardDaoImpl implements DashboardDao {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Khởi tạo JdbcDashboardDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcDashboardDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Trả về giá trị AdminStats được đóng gói trong đối tượng JdbcDashboardDaoImpl.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Override
    public DashboardStats getAdminStats() {
        return jdbcTemplate.queryForObject("""
                SELECT
                    (SELECT COUNT(*) FROM customers WHERE deleted_at IS NULL) AS active_customers,
                    (SELECT COUNT(*) FROM teachers WHERE deleted_at IS NULL AND status = 'ACTIVE') AS active_teachers,
                    (SELECT COUNT(*) FROM classes WHERE deleted_at IS NULL AND end_date >= CURRENT_DATE) AS active_classes,
                    (SELECT COUNT(*) FROM registrations WHERE deleted_at IS NULL AND status = 'PENDING') AS pending_registrations
                """, (rs, rowNum) -> new DashboardStats(rs.getLong("active_customers"),
                rs.getLong("active_teachers"), rs.getLong("active_classes"),
                rs.getLong("pending_registrations")));
    }
}
