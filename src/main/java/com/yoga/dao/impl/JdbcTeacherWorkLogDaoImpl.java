package com.yoga.dao.impl;

import com.yoga.dao.TeacherWorkLogDao;
import com.yoga.dao.WorkLogTotals;
import com.yoga.entity.TeacherWorkLog;
import com.yoga.enums.WorkLogStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** DAO chấm công với SQL tính phút/tiền được phê duyệt và khóa dòng lương. */
@Repository
public class JdbcTeacherWorkLogDaoImpl implements TeacherWorkLogDao {
    private final JdbcTemplate jdbcTemplate;

    public JdbcTeacherWorkLogDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long insertPending(long teacherId, long sessionId, LocalDateTime actualStart,
                              LocalDateTime actualEnd, BigDecimal hourlyRate, String note) {
        org.springframework.jdbc.support.KeyHolder keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO teacher_work_logs
                        (teacher_id, session_id, actual_start, actual_end, hourly_rate_snapshot, note)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, teacherId);
            statement.setLong(2, sessionId);
            statement.setTimestamp(3, Timestamp.valueOf(actualStart));
            statement.setTimestamp(4, Timestamp.valueOf(actualEnd));
            statement.setBigDecimal(5, hourlyRate);
            statement.setString(6, note);
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) throw new IllegalStateException("Không nhận được mã bản ghi công.");
        return keyHolder.getKey().longValue();
    }

    @Override
    public Optional<TeacherWorkLog> findById(long id) {
        return jdbcTemplate.query("""
                SELECT id, teacher_id, session_id, actual_start, actual_end, approved_minutes,
                       hourly_rate_snapshot, amount, status, note
                FROM teacher_work_logs WHERE id = ?
                """, (rs, rowNum) -> new TeacherWorkLog(rs.getLong("id"), rs.getLong("teacher_id"),
                rs.getLong("session_id"), rs.getTimestamp("actual_start").toLocalDateTime(),
                rs.getTimestamp("actual_end").toLocalDateTime(), rs.getInt("approved_minutes"),
                rs.getBigDecimal("hourly_rate_snapshot"), rs.getBigDecimal("amount"),
                WorkLogStatus.valueOf(rs.getString("status")), rs.getString("note")), id).stream().findFirst();
    }

    @Override
    public List<TeacherWorkLog> findForTeacher(long teacherId) {
        return jdbcTemplate.query("""
                SELECT id, teacher_id, session_id, actual_start, actual_end, approved_minutes,
                       hourly_rate_snapshot, amount, status, note
                FROM teacher_work_logs WHERE teacher_id = ? ORDER BY actual_start DESC
                """, (rs, rowNum) -> new TeacherWorkLog(rs.getLong("id"), rs.getLong("teacher_id"),
                rs.getLong("session_id"), rs.getTimestamp("actual_start").toLocalDateTime(),
                rs.getTimestamp("actual_end").toLocalDateTime(), rs.getInt("approved_minutes"),
                rs.getBigDecimal("hourly_rate_snapshot"), rs.getBigDecimal("amount"),
                WorkLogStatus.valueOf(rs.getString("status")), rs.getString("note")), teacherId);
    }

    @Override
    public List<TeacherWorkLog> findPending() {
        return jdbcTemplate.query("""
                SELECT id, teacher_id, session_id, actual_start, actual_end, approved_minutes,
                       hourly_rate_snapshot, amount, status, note
                FROM teacher_work_logs WHERE status = 'PENDING' ORDER BY actual_start, id
                """, (rs, rowNum) -> new TeacherWorkLog(rs.getLong("id"), rs.getLong("teacher_id"),
                rs.getLong("session_id"), rs.getTimestamp("actual_start").toLocalDateTime(),
                rs.getTimestamp("actual_end").toLocalDateTime(), rs.getInt("approved_minutes"),
                rs.getBigDecimal("hourly_rate_snapshot"), rs.getBigDecimal("amount"),
                WorkLogStatus.valueOf(rs.getString("status")), rs.getString("note")));
    }

    @Override
    public void updateApproval(long id, WorkLogStatus status, int approvedMinutes, BigDecimal amount, Long approvedBy) {
        int changed = jdbcTemplate.update("""
                UPDATE teacher_work_logs
                SET status = ?, approved_minutes = ?, amount = ?, approved_by = ?,
                    approved_at = CURRENT_TIMESTAMP
                WHERE id = ? AND status = 'PENDING'
                """, status.name(), approvedMinutes, amount, approvedBy, id);
        if (changed != 1) throw new IllegalStateException("Bản ghi công đã được xử lý.");
    }

    @Override
    public List<Long> lockApprovedLogs(long teacherId, LocalDate start, LocalDate end) {
        return jdbcTemplate.query("""
                SELECT id FROM teacher_work_logs
                WHERE teacher_id = ? AND status = 'APPROVED' AND payroll_id IS NULL
                  AND DATE(actual_start) BETWEEN ? AND ?
                ORDER BY actual_start, id FOR UPDATE
                """, (rs, rowNum) -> rs.getLong("id"), teacherId, start, end);
    }

    @Override
    public WorkLogTotals summarizeLogs(List<Long> logIds) {
        if (logIds.isEmpty()) return new WorkLogTotals(0, BigDecimal.ZERO);
        String placeholders = String.join(",", java.util.Collections.nCopies(logIds.size(), "?"));
        return jdbcTemplate.queryForObject("""
                SELECT COALESCE(SUM(approved_minutes), 0) AS minutes,
                       COALESCE(SUM(amount), 0) AS amount
                FROM teacher_work_logs WHERE id IN (""" + placeholders + ")",
                (rs, rowNum) -> new WorkLogTotals(rs.getInt("minutes"), rs.getBigDecimal("amount")),
                logIds.toArray());
    }

    @Override
    public void attachToPayroll(List<Long> logIds, long payrollId) {
        if (logIds.isEmpty()) throw new IllegalArgumentException("Không có công đã duyệt trong kỳ.");
        jdbcTemplate.batchUpdate("UPDATE teacher_work_logs SET payroll_id = ? WHERE id = ? AND status = 'APPROVED' AND payroll_id IS NULL",
                logIds, 200, (ps, id) -> {
                    ps.setLong(1, payrollId);
                    ps.setLong(2, id);
                });
    }

    @Override
    public void markPayrollLogsPaid(long payrollId) {
        jdbcTemplate.update("""
                UPDATE teacher_work_logs SET status = 'PAID'
                WHERE payroll_id = ? AND status = 'APPROVED'
                """, payrollId);
    }
}
