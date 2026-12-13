package com.yoga.dao.impl;

import com.yoga.dao.TeacherDao;
import com.yoga.entity.Teacher;
import com.yoga.enums.TeacherStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** DAO hồ sơ giảng viên với SQL rõ ràng và các truy vấn tổng hợp. */
@Repository
public class JdbcTeacherDaoImpl implements TeacherDao {
    private static final String COLUMNS =
            "id, name, email, phone, birthday, exp_year, specialty, description, status";
    private static final RowMapper<Teacher> TEACHER_ROW_MAPPER = (rs, rowNum) ->
            new Teacher(rs.getLong("id"), rs.getString("name"), rs.getString("email"),
                    rs.getString("phone"), rs.getDate("birthday").toLocalDate(), rs.getInt("exp_year"),
                    rs.getString("specialty"), rs.getString("description"),
                    TeacherStatus.valueOf(rs.getString("status")));

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbcTemplate;

    public JdbcTeacherDaoImpl(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbcTemplate = namedJdbcTemplate;
    }

    @Override
    public List<Teacher> search(String keyword) {
        String term = keyword == null ? "" : keyword.trim();
        String like = "%" + term + "%";
        return jdbcTemplate.query("SELECT " + COLUMNS + """
                FROM teachers
                WHERE deleted_at IS NULL
                  AND (? = '' OR name LIKE ? OR email LIKE ? OR phone LIKE ?)
                ORDER BY name, id
                """, TEACHER_ROW_MAPPER, term, like, like, like);
    }

    @Override
    public List<Teacher> findPublicProfiles() {
        return jdbcTemplate.query("SELECT " + COLUMNS + """
                FROM teachers
                WHERE deleted_at IS NULL AND status = 'ACTIVE'
                ORDER BY name
                """, TEACHER_ROW_MAPPER);
    }

    @Override
    public Optional<Teacher> findActiveById(long id) {
        return jdbcTemplate.query("SELECT " + COLUMNS
                        + " FROM teachers WHERE id = ? AND deleted_at IS NULL",
                TEACHER_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public boolean existsEmail(String email, Long exceptId) {
        if (exceptId == null) {
            return jdbcTemplate.queryForObject("""
                    SELECT EXISTS(SELECT 1 FROM teachers
                        WHERE LOWER(email) = LOWER(?) AND deleted_at IS NULL)
                    """, Boolean.class, email);
        }
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM teachers
                    WHERE LOWER(email) = LOWER(?) AND deleted_at IS NULL AND id <> ?)
                """, Boolean.class, email, exceptId);
    }

    @Override
    public boolean existsPhone(String phone, Long exceptId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM teachers
                    WHERE phone = ? AND deleted_at IS NULL AND (? IS NULL OR id <> ?))
                """, Boolean.class, phone, exceptId, exceptId);
    }

    @Override
    public boolean hasCurrentClasses(long teacherId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM classes
                    WHERE teacher_id = ? AND deleted_at IS NULL AND end_date >= CURRENT_DATE)
                """, Boolean.class, teacherId);
    }

    @Override
    public boolean lockActiveTeacher(long teacherId) {
        return !jdbcTemplate.query("""
                SELECT id FROM teachers WHERE id = ? AND deleted_at IS NULL AND status <> 'INACTIVE' FOR UPDATE
                """, (rs, rowNum) -> rs.getLong(1), teacherId).isEmpty();
    }

    @Override
    public long insert(Teacher teacher) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO teachers
                        (name, phone, email, birthday, exp_year, specialty, description, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            bind(statement, teacher);
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Database không trả về mã giảng viên vừa tạo.");
        }
        return keyHolder.getKey().longValue();
    }

    @Override
    public void update(Teacher teacher) {
        int updated = jdbcTemplate.update("""
                UPDATE teachers SET name = ?, phone = ?, email = ?, birthday = ?, exp_year = ?,
                    specialty = ?, description = ?, status = ?
                WHERE id = ? AND deleted_at IS NULL
                """, teacher.getFullName(), teacher.getPhone(), teacher.getEmail(),
                java.sql.Date.valueOf(teacher.getBirthday()), teacher.getExperienceYears(),
                teacher.getSpecialty(), teacher.getDescription(), teacher.getStatus().name(), teacher.getId());
        if (updated != 1) {
            throw new IllegalStateException("Hồ sơ giảng viên không tồn tại hoặc đã xóa.");
        }
    }

    @Override
    public void softDelete(long teacherId) {
        int updated = jdbcTemplate.update("""
                UPDATE teachers SET status = 'INACTIVE', deleted_at = CURRENT_TIMESTAMP
                WHERE id = ? AND deleted_at IS NULL
                """, teacherId);
        if (updated != 1) {
            throw new IllegalStateException("Không thể xóa hồ sơ giảng viên đã bị thay đổi.");
        }
    }

    @Override
    public Map<Long, Integer> assignedClassCounts(Collection<Long> teacherIds) {
        if (teacherIds == null || teacherIds.isEmpty()) return Map.of();
        MapSqlParameterSource parameters = new MapSqlParameterSource("ids", teacherIds);
        return namedJdbcTemplate.query("""
                SELECT teacher_id, COUNT(*) AS class_count
                FROM classes
                WHERE teacher_id IN (:ids) AND deleted_at IS NULL AND end_date >= CURRENT_DATE
                GROUP BY teacher_id
                """, parameters, rs -> {
            Map<Long, Integer> counts = new java.util.HashMap<>();
            while (rs.next()) counts.put(rs.getLong("teacher_id"), rs.getInt("class_count"));
            return counts;
        });
    }

    private static void bind(PreparedStatement statement, Teacher teacher) throws java.sql.SQLException {
        statement.setString(1, teacher.getFullName());
        statement.setString(2, teacher.getPhone());
        statement.setString(3, teacher.getEmail());
        statement.setDate(4, java.sql.Date.valueOf(teacher.getBirthday()));
        statement.setInt(5, teacher.getExperienceYears());
        statement.setString(6, teacher.getSpecialty());
        statement.setString(7, teacher.getDescription());
        statement.setString(8, teacher.getStatus().name());
    }
}
