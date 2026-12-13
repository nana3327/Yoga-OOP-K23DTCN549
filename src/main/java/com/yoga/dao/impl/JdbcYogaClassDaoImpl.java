package com.yoga.dao.impl;

import com.yoga.dao.YogaClassDao;
import com.yoga.entity.YogaClass;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Time;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** DAO lớp học với JOIN aggregate sức chứa bằng JdbcTemplate. */
@Repository
public class JdbcYogaClassDaoImpl implements YogaClassDao {
    private static final RowMapper<YogaClass> CLASS_ROW_MAPPER = (rs, rowNum) -> {
        Set<Integer> weekdays = Arrays.stream(rs.getString("weekdays").split(","))
                .map(String::trim).map(Integer::parseInt).collect(Collectors.toUnmodifiableSet());
        return new YogaClass(rs.getLong("id"), rs.getLong("teacher_id"), rs.getString("name"), weekdays,
                rs.getTime("start_time").toLocalTime(), rs.getTime("end_time").toLocalTime(),
                rs.getDate("start_date").toLocalDate(), rs.getDate("end_date").toLocalDate(),
                rs.getInt("quantity"), rs.getBigDecimal("price"), rs.getString("location"),
                rs.getString("description"), rs.getInt("confirmed_count"));
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcYogaClassDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<YogaClass> findAll(Long teacherId, boolean includeFull) {
        StringBuilder sql = new StringBuilder("""
                SELECT c.id, c.teacher_id, c.name, c.weekdays, c.start_time, c.end_time,
                       c.start_date, c.end_date, c.quantity, c.price, c.location, c.description,
                       COUNT(r.id) AS confirmed_count
                FROM classes c
                LEFT JOIN registrations r ON r.class_id = c.id
                    AND r.status = 'CONFIRMED' AND r.deleted_at IS NULL
                WHERE c.deleted_at IS NULL
                """);
        if (teacherId != null) sql.append(" AND c.teacher_id = ?");
        sql.append(" GROUP BY c.id");
        if (!includeFull) sql.append(" HAVING confirmed_count < c.quantity");
        sql.append(" ORDER BY c.start_date, c.start_time, c.id");
        return teacherId == null
                ? jdbcTemplate.query(sql.toString(), CLASS_ROW_MAPPER)
                : jdbcTemplate.query(sql.toString(), CLASS_ROW_MAPPER, teacherId);
    }

    @Override
    public Optional<YogaClass> findById(long id) {
        return jdbcTemplate.query("""
                SELECT c.id, c.teacher_id, c.name, c.weekdays, c.start_time, c.end_time,
                       c.start_date, c.end_date, c.quantity, c.price, c.location, c.description,
                       (SELECT COUNT(*) FROM registrations r
                        WHERE r.class_id = c.id AND r.status = 'CONFIRMED' AND r.deleted_at IS NULL) AS confirmed_count
                FROM classes c WHERE c.id = ? AND c.deleted_at IS NULL
                """, CLASS_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<YogaClass> lockById(long id) {
        return jdbcTemplate.query("""
                SELECT c.id, c.teacher_id, c.name, c.weekdays, c.start_time, c.end_time,
                       c.start_date, c.end_date, c.quantity, c.price, c.location, c.description,
                       (SELECT COUNT(*) FROM registrations r
                        WHERE r.class_id = c.id AND r.status = 'CONFIRMED' AND r.deleted_at IS NULL) AS confirmed_count
                FROM classes c WHERE c.id = ? AND c.deleted_at IS NULL FOR UPDATE
                """, CLASS_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public boolean hasActiveRegistrations(long classId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM registrations
                    WHERE class_id = ? AND status IN ('PENDING','CONFIRMED') AND deleted_at IS NULL)
                """, Boolean.class, classId);
    }

    @Override
    public boolean hasSessions(long classId) {
        return jdbcTemplate.queryForObject("SELECT EXISTS(SELECT 1 FROM class_sessions WHERE class_id = ?)",
                Boolean.class, classId);
    }

    @Override
    public long insert(YogaClass yogaClass) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO classes
                        (teacher_id, name, weekdays, start_time, end_time, start_date, end_date,
                         quantity, price, location, description)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            bind(statement, yogaClass);
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) throw new IllegalStateException("Không nhận được mã lớp mới.");
        return keyHolder.getKey().longValue();
    }

    @Override
    public void update(YogaClass yogaClass) {
        jdbcTemplate.update("""
                UPDATE classes SET teacher_id = ?, name = ?, weekdays = ?, start_time = ?, end_time = ?,
                    start_date = ?, end_date = ?, quantity = ?, price = ?, location = ?, description = ?
                WHERE id = ? AND deleted_at IS NULL
                """, yogaClass.getTeacherId(), yogaClass.getName(), weekdayCsv(yogaClass),
                Time.valueOf(yogaClass.getStartTime()), Time.valueOf(yogaClass.getEndTime()),
                java.sql.Date.valueOf(yogaClass.getStartDate()), java.sql.Date.valueOf(yogaClass.getEndDate()),
                yogaClass.getCapacity(), yogaClass.getMonthlyPrice(), yogaClass.getLocation(),
                yogaClass.getDescription(), yogaClass.getId());
    }

    @Override
    public void softDelete(long id) {
        int changed = jdbcTemplate.update("""
                UPDATE classes SET deleted_at = CURRENT_TIMESTAMP
                WHERE id = ? AND deleted_at IS NULL
                  AND NOT EXISTS (SELECT 1 FROM registrations r WHERE r.class_id = classes.id)
                  AND NOT EXISTS (SELECT 1 FROM class_sessions s WHERE s.class_id = classes.id)
                """, id);
        if (changed != 1) {
            throw new IllegalStateException("Lớp đã có đăng ký/buổi học hoặc không còn hoạt động, không thể xóa.");
        }
    }

    private static void bind(PreparedStatement statement, YogaClass yogaClass) throws java.sql.SQLException {
        statement.setLong(1, yogaClass.getTeacherId());
        statement.setString(2, yogaClass.getName());
        statement.setString(3, weekdayCsv(yogaClass));
        statement.setTime(4, Time.valueOf(yogaClass.getStartTime()));
        statement.setTime(5, Time.valueOf(yogaClass.getEndTime()));
        statement.setDate(6, java.sql.Date.valueOf(yogaClass.getStartDate()));
        statement.setDate(7, java.sql.Date.valueOf(yogaClass.getEndDate()));
        statement.setInt(8, yogaClass.getCapacity());
        statement.setBigDecimal(9, yogaClass.getMonthlyPrice());
        statement.setString(10, yogaClass.getLocation());
        statement.setString(11, yogaClass.getDescription());
    }

    private static String weekdayCsv(YogaClass yogaClass) {
        return yogaClass.getWeekdays().stream().sorted().map(String::valueOf).collect(Collectors.joining(","));
    }
}
