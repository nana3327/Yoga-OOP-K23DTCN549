package com.yoga.dao.impl;

import com.yoga.dao.UserDao;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;

/** DAO tài khoản triển khai bằng Spring JdbcTemplate. */
@Repository
public class JdbcUserDaoImpl implements UserDao {
    private static final RowMapper<User> USER_ROW_MAPPER = (rs, rowNum) -> {
        long customerId = rs.getLong("customer_id");
        Long nullableCustomerId = rs.wasNull() ? null : customerId;
        long teacherId = rs.getLong("teacher_id");
        Long nullableTeacherId = rs.wasNull() ? null : teacherId;
        return new User(rs.getLong("id"), rs.getString("username"), rs.getString("email"),
                rs.getString("password_hash"), Role.valueOf(rs.getString("role")),
                nullableCustomerId, nullableTeacherId, rs.getBoolean("active"));
    };

    private final JdbcTemplate jdbcTemplate;

    /**
     * Khởi tạo JdbcUserDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcUserDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Truy vấn dữ liệu JdbcUserDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param identifier giá trị identifier phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public Optional<User> findActiveByIdentifier(String identifier) {
        return jdbcTemplate.query("""
                SELECT u.id, u.username, u.email, u.password_hash, u.role,
                       u.customer_id, u.teacher_id, u.active
                FROM users u
                WHERE (LOWER(u.username) = LOWER(?) OR LOWER(u.email) = LOWER(?))
                  AND u.active = TRUE AND u.deleted_at IS NULL
                  AND (u.customer_id IS NULL OR EXISTS (
                       SELECT 1 FROM customers c WHERE c.id = u.customer_id AND c.deleted_at IS NULL))
                  AND (u.teacher_id IS NULL OR EXISTS (
                       SELECT 1 FROM teachers t WHERE t.id = u.teacher_id AND t.deleted_at IS NULL))
                LIMIT 1
                """, USER_ROW_MAPPER, identifier, identifier).stream().findFirst();
    }

    /**
     * Tạo mới dữ liệu JdbcUserDaoImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param user giá trị user phục vụ thao tác
     */
    @Override
    public void insert(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    /**
                     * Thực hiện thao tác users trong phạm vi trách nhiệm của JdbcUserDaoImpl.
                     * @param username tên đăng nhập dùng để xác định người thao tác
                     * @param email email cần kiểm tra hoặc lưu
                     * @param password_hash giá trị password_hash phục vụ thao tác
                     * @param role giá trị role phục vụ thao tác
                     * @param customer_id giá trị customer_id phục vụ thao tác
                     * @param teacher_id giá trị teacher_id phục vụ thao tác
                     * @param RETURN_GENERATED_KEYS giá trị RETURN_GENERATED_KEYS phục vụ thao tác
                     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                     */
                    INSERT INTO users (username, email, password_hash, role, customer_id, teacher_id, active)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole().name());
            if (user.getCustomerId() == null) statement.setNull(5, java.sql.Types.BIGINT);
            else statement.setLong(5, user.getCustomerId());
            if (user.getTeacherId() == null) statement.setNull(6, java.sql.Types.BIGINT);
            else statement.setLong(6, user.getTeacherId());
            statement.setBoolean(7, user.isActive());
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Database không trả về mã tài khoản vừa tạo.");
        }
    }

    /**
     * Cập nhật thuộc tính TeacherAccountActive của đối tượng JdbcUserDaoImpl.
     * @param teacherId mã giảng viên
     * @param active giá trị active phục vụ thao tác
     */
    @Override
    public void setTeacherAccountActive(long teacherId, boolean active) {
        jdbcTemplate.update("UPDATE users SET active = ? WHERE teacher_id = ? AND deleted_at IS NULL",
                active, teacherId);
    }

    /**
     * Cập nhật dữ liệu JdbcUserDaoImpl và các liên kết nghiệp vụ tương ứng.
     * @param teacherId mã giảng viên
     * @param email email cần kiểm tra hoặc lưu
     */
    @Override
    public void updateTeacherAccountEmail(long teacherId, String email) {
        jdbcTemplate.update("UPDATE users SET email = ? WHERE teacher_id = ? AND deleted_at IS NULL",
                email, teacherId);
    }

    /**
     * Kiểm tra ràng buộc JdbcUserDaoImpl tương ứng với điều kiện được cung cấp.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean existsUsername(String username) {
        return jdbcTemplate.queryForObject("SELECT EXISTS(SELECT 1 FROM users WHERE LOWER(username) = LOWER(?))",
                Boolean.class, username);
    }

    /**
     * Kiểm tra ràng buộc JdbcUserDaoImpl tương ứng với điều kiện được cung cấp.
     * @param email email cần kiểm tra hoặc lưu
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean existsEmail(String email) {
        return jdbcTemplate.queryForObject("SELECT EXISTS(SELECT 1 FROM users WHERE LOWER(email) = LOWER(?))",
                Boolean.class, email);
    }

    /**
     * Cập nhật thuộc tính CustomerAccountActive của đối tượng JdbcUserDaoImpl.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param active giá trị active phục vụ thao tác
     */
    @Override
    public void setCustomerAccountActive(long customerId, boolean active) {
        jdbcTemplate.update("UPDATE users SET active = ? WHERE customer_id = ? AND deleted_at IS NULL",
                active, customerId);
    }

    /**
     * Cập nhật dữ liệu JdbcUserDaoImpl và các liên kết nghiệp vụ tương ứng.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param email email cần kiểm tra hoặc lưu
     */
    @Override
    public void updateCustomerAccountEmail(long customerId, String email) {
        jdbcTemplate.update("UPDATE users SET email = ? WHERE customer_id = ? AND deleted_at IS NULL",
                email, customerId);
    }
}
