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

    public JdbcClassReviewDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean canReview(long customerId, long classId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1 FROM registrations r
                    JOIN attendances a ON a.registration_id = r.id
                    JOIN class_sessions s ON s.id = a.session_id AND s.class_id = r.class_id
                    WHERE r.customer_id = ? AND r.class_id = ?
                      AND r.status = 'CONFIRMED' AND s.status = 'COMPLETED'
                      AND a.status IN ('PRESENT', 'LATE'))
                """, Boolean.class, customerId, classId);
    }

    @Override
    public boolean hasReviewed(long customerId, long classId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM class_reviews WHERE customer_id = ? AND class_id = ?)
                """, Boolean.class, customerId, classId);
    }

    @Override
    public void insert(ClassReview review) {
        jdbcTemplate.update("""
                INSERT INTO class_reviews (customer_id, class_id, rating, comment)
                VALUES (?, ?, ?, ?)
                """, review.getCustomerId(), review.getClassId(), review.getRating(), review.getComment());
    }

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
