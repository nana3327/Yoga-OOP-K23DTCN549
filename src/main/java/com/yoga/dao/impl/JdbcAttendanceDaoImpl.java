package com.yoga.dao.impl;

import com.yoga.dao.AttendanceDao;
import com.yoga.dto.AttendanceHistory;
import com.yoga.dto.AttendanceRosterRow;
import com.yoga.enums.AttendanceStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** DAO điểm danh, roster và lịch sử sử dụng JOIN thay vì truy vấn lặp theo từng học viên. */
@Repository
public class JdbcAttendanceDaoImpl implements AttendanceDao {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Khởi tạo JdbcAttendanceDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcAttendanceDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Truy vấn dữ liệu JdbcAttendanceDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param sessionId mã buổi học
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public List<AttendanceRosterRow> findRosterForSession(long sessionId) {
        return jdbcTemplate.query("""
                SELECT r.id AS registration_id, c.id AS customer_id, c.name, c.phone,
                       a.status, a.note
                FROM class_sessions s
                JOIN registrations r ON r.class_id = s.class_id
                    AND r.status = 'CONFIRMED' AND r.deleted_at IS NULL
                JOIN customers c ON c.id = r.customer_id AND c.deleted_at IS NULL
                LEFT JOIN attendances a ON a.registration_id = r.id AND a.session_id = s.id
                WHERE s.id = ?
                ORDER BY c.name, r.id
                """, (rs, rowNum) -> new AttendanceRosterRow(rs.getLong("registration_id"),
                rs.getLong("customer_id"), rs.getString("name"), rs.getString("phone"),
                rs.getString("status"), rs.getString("note")), sessionId);
    }

    /**
     * Truy vấn dữ liệu JdbcAttendanceDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param customerId giá trị customerId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public List<AttendanceHistory> findHistoryForCustomer(long customerId) {
        return jdbcTemplate.query("""
                SELECT cl.name AS class_name, s.starts_at, a.status, a.note
                FROM attendances a
                JOIN registrations r ON r.id = a.registration_id
                JOIN class_sessions s ON s.id = a.session_id
                JOIN classes cl ON cl.id = s.class_id
                WHERE r.customer_id = ?
                ORDER BY s.starts_at DESC
                """, (rs, rowNum) -> new AttendanceHistory(rs.getString("class_name"),
                rs.getTimestamp("starts_at").toLocalDateTime(), rs.getString("status"),
                rs.getString("note")), customerId);
    }

    /**
     * Thực hiện thao tác upsert trong phạm vi trách nhiệm của JdbcAttendanceDaoImpl.
     * @param registrationId mã đăng ký lớp
     * @param sessionId mã buổi học
     * @param status trạng thái nghiệp vụ cần áp dụng
     * @param note ghi chú nghiệp vụ, có thể để trống
     * @param markedBy giá trị markedBy phục vụ thao tác
     */
    @Override
    public void upsert(long registrationId, long sessionId, AttendanceStatus status,
                       String note, long markedBy) {
        jdbcTemplate.update("""
                /**
                 * Thực hiện thao tác attendances trong phạm vi trách nhiệm của JdbcAttendanceDaoImpl.
                 * @param registration_id giá trị registration_id phục vụ thao tác
                 * @param session_id giá trị session_id phục vụ thao tác
                 * @param status trạng thái nghiệp vụ cần áp dụng
                 * @param note ghi chú nghiệp vụ, có thể để trống
                 * @param registrationId mã đăng ký lớp
                 * @param sessionId mã buổi học
                 * @param note ghi chú nghiệp vụ, có thể để trống
                 * @param markedBy giá trị markedBy phục vụ thao tác
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                INSERT INTO attendances (registration_id, session_id, status, note, marked_by)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note),
                                        marked_by = VALUES(marked_by), updated_at = CURRENT_TIMESTAMP
                """, registrationId, sessionId, status.name(), note, markedBy);
    }
}
