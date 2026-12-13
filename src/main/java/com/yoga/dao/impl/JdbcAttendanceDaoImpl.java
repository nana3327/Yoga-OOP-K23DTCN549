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

    public JdbcAttendanceDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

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

    @Override
    public void upsert(long registrationId, long sessionId, AttendanceStatus status,
                       String note, long markedBy) {
        jdbcTemplate.update("""
                INSERT INTO attendances (registration_id, session_id, status, note, marked_by)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE status = VALUES(status), note = VALUES(note),
                                        marked_by = VALUES(marked_by), updated_at = CURRENT_TIMESTAMP
                """, registrationId, sessionId, status.name(), note, markedBy);
    }
}
