package com.yoga.dao.impl;

import com.yoga.dao.ClassSessionDao;
import com.yoga.entity.ClassSession;
import com.yoga.enums.SessionStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

/** DAO buổi học cụ thể và batch insert bằng JdbcTemplate. */
@Repository
public class JdbcClassSessionDaoImpl implements ClassSessionDao {
    private static final RowMapper<ClassSession> SESSION_ROW_MAPPER = (rs, rowNum) ->
            new ClassSession(rs.getLong("id"), rs.getLong("class_id"), rs.getLong("teacher_id"),
                    rs.getTimestamp("starts_at").toLocalDateTime(), rs.getTimestamp("ends_at").toLocalDateTime(),
                    SessionStatus.valueOf(rs.getString("status")));

    private final JdbcTemplate jdbcTemplate;

    /**
     * Khởi tạo JdbcClassSessionDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcClassSessionDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Truy vấn dữ liệu JdbcClassSessionDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Override
    public java.util.Optional<ClassSession> findById(long id) {
        return jdbcTemplate.query("""
                SELECT id, class_id, teacher_id, starts_at, ends_at, status
                FROM class_sessions WHERE id = ?
                """, SESSION_ROW_MAPPER, id).stream().findFirst();
    }

    /**
     * Truy vấn dữ liệu JdbcClassSessionDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param classId giá trị classId phục vụ thao tác
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public List<ClassSession> findSessions(Long classId, Long teacherId) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, class_id, teacher_id, starts_at, ends_at, status
                FROM class_sessions WHERE 1 = 1
                """);
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (classId != null) {
            sql.append(" AND class_id = ?");
            args.add(classId);
        }
        if (teacherId != null) {
            sql.append(" AND teacher_id = ?");
            args.add(teacherId);
        }
        sql.append(" ORDER BY starts_at, id");
        return jdbcTemplate.query(sql.toString(), SESSION_ROW_MAPPER, args.toArray());
    }

    /**
     * Tạo mới dữ liệu JdbcClassSessionDaoImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param sessions giá trị sessions phục vụ thao tác
     */
    @Override
    public void insertBatch(List<ClassSession> sessions) {
        if (sessions.isEmpty()) return;
        jdbcTemplate.batchUpdate("""
                INSERT INTO class_sessions (class_id, teacher_id, starts_at, ends_at, status)
                VALUES (?, ?, ?, ?, ?)
                """, sessions, 200, (statement, session) -> {
            statement.setLong(1, session.getClassId());
            statement.setLong(2, session.getTeacherId());
            statement.setTimestamp(3, Timestamp.valueOf(session.getStartsAt()));
            statement.setTimestamp(4, Timestamp.valueOf(session.getEndsAt()));
            statement.setString(5, session.getStatus().name());
        });
    }

    /**
     * Tổng hợp số liệu JdbcClassSessionDaoImpl phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @param teacherId mã giảng viên
     * @return mã định danh hoặc giá trị số đã tính được
     */
    @Override
    public long completedMinutes(long teacherId) {
        Long minutes = jdbcTemplate.queryForObject("""
                /**
                 * Thực hiện thao tác COALESCE trong phạm vi trách nhiệm của JdbcClassSessionDaoImpl.
                 * @param class giá trị class phục vụ thao tác
                 * @param teacherId mã giảng viên
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                SELECT COALESCE(SUM(TIMESTAMPDIFF(MINUTE, starts_at, ends_at)), 0)
                FROM class_sessions WHERE teacher_id = ? AND status = 'COMPLETED'
                """, Long.class, teacherId);
        return minutes == null ? 0 : minutes;
    }

    /**
     * Cập nhật dữ liệu JdbcClassSessionDaoImpl và các liên kết nghiệp vụ tương ứng.
     * @param sessionId mã buổi học
     * @param status trạng thái nghiệp vụ cần áp dụng
     */
    @Override
    public void updateStatus(long sessionId, SessionStatus status) {
        int changed = jdbcTemplate.update("UPDATE class_sessions SET status = ? WHERE id = ?",
                status.name(), sessionId);
        if (changed != 1) throw new IllegalStateException("Buổi học không tồn tại.");
    }
}
