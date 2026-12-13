package com.yoga.dao.impl;

import com.yoga.dao.ClassReviewDao;
import com.yoga.entity.ClassReview;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

/** DAO review lớp học và giảng viên. */
@Repository
public class JdbcClassReviewDaoImpl implements ClassReviewDao {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Khởi tạo JdbcClassReviewDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcClassReviewDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Kiểm tra ràng buộc JdbcClassReviewDaoImpl tương ứng với điều kiện được cung cấp.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean canReview(long customerId, long classId) {
        return jdbcTemplate.queryForObject("""
                /**
                 * Kiểm tra ràng buộc JdbcClassReviewDaoImpl tương ứng với điều kiện được cung cấp.
                 * @param class giá trị class phục vụ thao tác
                 * @param customerId giá trị customerId phục vụ thao tác
                 * @param classId giá trị classId phục vụ thao tác
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                SELECT EXISTS(
                    SELECT 1 FROM registrations r
                    JOIN attendances a ON a.registration_id = r.id
                    JOIN class_sessions s ON s.id = a.session_id AND s.class_id = r.class_id
                    WHERE r.customer_id = ? AND r.class_id = ?
                      AND r.status = 'CONFIRMED' AND s.status = 'COMPLETED'
                      AND a.status IN ('PRESENT', 'LATE'))
                """, Boolean.class, customerId, classId);
    }

    /**
     * Kiểm tra ràng buộc JdbcClassReviewDaoImpl tương ứng với điều kiện được cung cấp.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean hasReviewed(long customerId, long classId) {
        return jdbcTemplate.queryForObject("""
                /**
                 * Kiểm tra ràng buộc JdbcClassReviewDaoImpl tương ứng với điều kiện được cung cấp.
                 * @param class giá trị class phục vụ thao tác
                 * @param customerId giá trị customerId phục vụ thao tác
                 * @param classId giá trị classId phục vụ thao tác
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                SELECT EXISTS(SELECT 1 FROM class_reviews WHERE customer_id = ? AND class_id = ?)
                """, Boolean.class, customerId, classId);
    }

    /**
     * Tạo mới dữ liệu JdbcClassReviewDaoImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param review giá trị review phục vụ thao tác
     */
    @Override
    public void insert(ClassReview review) {
        jdbcTemplate.update("""
                /**
                 * Thực hiện thao tác class_reviews trong phạm vi trách nhiệm của JdbcClassReviewDaoImpl.
                 * @param customer_id giá trị customer_id phục vụ thao tác
                 * @param class_id giá trị class_id phục vụ thao tác
                 * @param rating giá trị rating phục vụ thao tác
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                INSERT INTO class_reviews (customer_id, class_id, rating, comment)
                VALUES (?, ?, ?, ?)
                """, review.getCustomerId(), review.getClassId(), review.getRating(), review.getComment());
    }

    /**
     * Truy vấn dữ liệu JdbcClassReviewDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param classId giá trị classId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public List<ClassReview> findForClass(long classId) {
        return jdbcTemplate.query("""
                SELECT id, customer_id, class_id, rating, comment, created_at
                FROM class_reviews WHERE class_id = ? ORDER BY created_at DESC
                """, (rs, rowNum) -> {
            Timestamp created = rs.getTimestamp("created_at");
            return new ClassReview(rs.getLong("id"), rs.getLong("customer_id"), rs.getLong("class_id"),
                    rs.getInt("rating"), rs.getString("comment"),
                    created == null ? null : created.toLocalDateTime());
        }, classId);
    }

    /**
     * Truy vấn dữ liệu JdbcClassReviewDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public List<ClassReview> findForTeacher(long teacherId) {
        return jdbcTemplate.query("""
                SELECT rv.id, rv.customer_id, rv.class_id, rv.rating, rv.comment, rv.created_at
                FROM class_reviews rv
                JOIN classes cl ON cl.id = rv.class_id
                WHERE cl.teacher_id = ?
                ORDER BY rv.created_at DESC
                """, (rs, rowNum) -> {
            Timestamp created = rs.getTimestamp("created_at");
            return new ClassReview(rs.getLong("id"), rs.getLong("customer_id"), rs.getLong("class_id"),
                    rs.getInt("rating"), rs.getString("comment"),
                    created == null ? null : created.toLocalDateTime());
        }, teacherId);
    }
}
