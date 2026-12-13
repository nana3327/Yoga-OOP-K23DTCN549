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

    /**
     * Khởi tạo JdbcTeacherWorkLogDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcTeacherWorkLogDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Tạo mới dữ liệu JdbcTeacherWorkLogDaoImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param teacherId mã giảng viên
     * @param sessionId mã buổi học
     * @param actualStart thời điểm bắt đầu giảng dạy thực tế
     * @param actualEnd thời điểm kết thúc giảng dạy thực tế
     * @param hourlyRate giá trị hourlyRate phục vụ thao tác
     * @param note ghi chú nghiệp vụ, có thể để trống
     * @return mã định danh hoặc giá trị số đã tính được
     */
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

    /**
     * Truy vấn dữ liệu JdbcTeacherWorkLogDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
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

    /**
     * Truy vấn dữ liệu JdbcTeacherWorkLogDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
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

    /**
     * Truy vấn dữ liệu JdbcTeacherWorkLogDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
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

    /**
     * Cập nhật dữ liệu JdbcTeacherWorkLogDaoImpl và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param status trạng thái nghiệp vụ cần áp dụng
     * @param approvedMinutes giá trị approvedMinutes phục vụ thao tác
     * @param amount giá trị amount phục vụ thao tác
     * @param approvedBy giá trị approvedBy phục vụ thao tác
     */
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

    /**
     * Thực hiện thao tác lockApprovedLogs trong phạm vi trách nhiệm của JdbcTeacherWorkLogDaoImpl.
     * @param teacherId mã giảng viên
     * @param start ngày hoặc thời điểm bắt đầu
     * @param end ngày hoặc thời điểm kết thúc
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public List<Long> lockApprovedLogs(long teacherId, LocalDate start, LocalDate end) {
        return jdbcTemplate.query("""
                SELECT id FROM teacher_work_logs
                WHERE teacher_id = ? AND status = 'APPROVED' AND payroll_id IS NULL
                  /**
                   * Thực hiện thao tác DATE trong phạm vi trách nhiệm của JdbcTeacherWorkLogDaoImpl.
                   * @param actual_start giá trị actual_start phục vụ thao tác
                   * @param teacherId mã giảng viên
                   * @param start ngày hoặc thời điểm bắt đầu
                   * @param end ngày hoặc thời điểm kết thúc
                   * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                   */
                  AND DATE(actual_start) BETWEEN ? AND ?
                ORDER BY actual_start, id FOR UPDATE
                """, (rs, rowNum) -> rs.getLong("id"), teacherId, start, end);
    }

    /**
     * Tổng hợp số liệu JdbcTeacherWorkLogDaoImpl phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @param logIds giá trị logIds phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Override
    public WorkLogTotals summarizeLogs(List<Long> logIds) {
        if (logIds.isEmpty()) return new WorkLogTotals(0, BigDecimal.ZERO);
        String placeholders = String.join(",", java.util.Collections.nCopies(logIds.size(), "?"));
        return jdbcTemplate.queryForObject("""
                /**
                 * Thực hiện thao tác COALESCE trong phạm vi trách nhiệm của JdbcTeacherWorkLogDaoImpl.
                 * @param minutes giá trị minutes phục vụ thao tác
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                SELECT COALESCE(SUM(approved_minutes), 0) AS minutes,
                       COALESCE(SUM(amount), 0) AS amount
                FROM teacher_work_logs WHERE id IN (""" + placeholders + ")",
                (rs, rowNum) -> new WorkLogTotals(rs.getInt("minutes"), rs.getBigDecimal("amount")),
                logIds.toArray());
    }

    /**
     * Cập nhật dữ liệu JdbcTeacherWorkLogDaoImpl và các liên kết nghiệp vụ tương ứng.
     * @param logIds giá trị logIds phục vụ thao tác
     * @param payrollId mã bảng lương
     */
    @Override
    public void attachToPayroll(List<Long> logIds, long payrollId) {
        if (logIds.isEmpty()) throw new IllegalArgumentException("Không có công đã duyệt trong kỳ.");
        jdbcTemplate.batchUpdate("UPDATE teacher_work_logs SET payroll_id = ? WHERE id = ? AND status = 'APPROVED' AND payroll_id IS NULL",
                logIds, 200, (ps, id) -> {
                    ps.setLong(1, payrollId);
                    ps.setLong(2, id);
                });
    }

    /**
     * Thực hiện thao tác markPayrollLogsPaid trong phạm vi trách nhiệm của JdbcTeacherWorkLogDaoImpl.
     * @param payrollId mã bảng lương
     */
    @Override
    public void markPayrollLogsPaid(long payrollId) {
        jdbcTemplate.update("""
                UPDATE teacher_work_logs SET status = 'PAID'
                WHERE payroll_id = ? AND status = 'APPROVED'
                """, payrollId);
    }
}
