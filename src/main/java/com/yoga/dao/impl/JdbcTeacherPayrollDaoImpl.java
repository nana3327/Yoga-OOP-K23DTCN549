package com.yoga.dao.impl;

import com.yoga.dao.TeacherPayrollDao;
import com.yoga.entity.TeacherPayroll;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

/** DAO bảng lương tổng hợp theo giáo viên và khoảng ngày. */
@Repository
public class JdbcTeacherPayrollDaoImpl implements TeacherPayrollDao {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Khởi tạo JdbcTeacherPayrollDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcTeacherPayrollDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Tạo mới dữ liệu JdbcTeacherPayrollDaoImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param teacherId mã giảng viên
     * @param start ngày hoặc thời điểm bắt đầu
     * @param end ngày hoặc thời điểm kết thúc
     * @param minutes giá trị minutes phục vụ thao tác
     * @param amount giá trị amount phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    @Override
    public long insert(long teacherId, java.time.LocalDate start, java.time.LocalDate end,
                       int minutes, BigDecimal amount) {
        org.springframework.jdbc.support.KeyHolder keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO teacher_payrolls
                        (teacher_id, period_start, period_end, approved_minutes, total_amount, status)
                    VALUES (?, ?, ?, ?, ?, 'APPROVED')
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, teacherId);
            statement.setDate(2, Date.valueOf(start));
            statement.setDate(3, Date.valueOf(end));
            statement.setInt(4, minutes);
            statement.setBigDecimal(5, amount);
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) throw new IllegalStateException("Không nhận được mã bảng lương.");
        return keyHolder.getKey().longValue();
    }

    /**
     * Truy vấn dữ liệu JdbcTeacherPayrollDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public List<TeacherPayroll> findAll(Long teacherId) {
        String sql = """
                SELECT id, teacher_id, period_start, period_end, approved_minutes, total_amount, status
                FROM teacher_payrolls
                """ + (teacherId == null ? "" : " WHERE teacher_id = ?") + " ORDER BY period_start DESC, id DESC";
        var mapper = (org.springframework.jdbc.core.RowMapper<TeacherPayroll>) (rs, rowNum) ->
                new TeacherPayroll(rs.getLong("id"), rs.getLong("teacher_id"),
                        rs.getDate("period_start").toLocalDate(), rs.getDate("period_end").toLocalDate(),
                        rs.getInt("approved_minutes"), rs.getBigDecimal("total_amount"), rs.getString("status"));
        return teacherId == null ? jdbcTemplate.query(sql, mapper) : jdbcTemplate.query(sql, mapper, teacherId);
    }

    /**
     * Truy vấn dữ liệu JdbcTeacherPayrollDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public Optional<TeacherPayroll> findById(long id) {
        return jdbcTemplate.query("""
                SELECT id, teacher_id, period_start, period_end, approved_minutes, total_amount, status
                FROM teacher_payrolls WHERE id = ?
                """, (rs, rowNum) -> new TeacherPayroll(rs.getLong("id"), rs.getLong("teacher_id"),
                rs.getDate("period_start").toLocalDate(), rs.getDate("period_end").toLocalDate(),
                rs.getInt("approved_minutes"), rs.getBigDecimal("total_amount"), rs.getString("status")),
                id).stream().findFirst();
    }

    /**
     * Ghi nhận bảng lương đã thanh toán và đồng bộ trạng thái các bản ghi công liên quan.
     * @param id mã định danh của đối tượng
     */
    @Override
    public void markPaid(long id) {
        int changed = jdbcTemplate.update("""
                UPDATE teacher_payrolls SET status = 'PAID'
                WHERE id = ? AND status = 'APPROVED'
                """, id);
        if (changed != 1) throw new IllegalStateException("Bảng lương không ở trạng thái có thể thanh toán.");
    }
}
