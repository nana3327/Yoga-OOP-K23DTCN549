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

    /**
     * Khởi tạo JdbcYogaClassDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcYogaClassDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Truy vấn dữ liệu JdbcYogaClassDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @param includeFull giá trị includeFull phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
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

    /**
     * Truy vấn dữ liệu JdbcYogaClassDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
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

    /**
     * Thực hiện thao tác lockById trong phạm vi trách nhiệm của JdbcYogaClassDaoImpl.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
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

    /**
     * Kiểm tra ràng buộc JdbcYogaClassDaoImpl tương ứng với điều kiện được cung cấp.
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean hasActiveRegistrations(long classId) {
        return jdbcTemplate.queryForObject("""
                /**
                 * Kiểm tra ràng buộc JdbcYogaClassDaoImpl tương ứng với điều kiện được cung cấp.
                 * @param class giá trị class phục vụ thao tác
                 * @param classId giá trị classId phục vụ thao tác
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                SELECT EXISTS(SELECT 1 FROM registrations
                    WHERE class_id = ? AND status IN ('PENDING','CONFIRMED') AND deleted_at IS NULL)
                """, Boolean.class, classId);
    }

    /**
     * Kiểm tra ràng buộc JdbcYogaClassDaoImpl tương ứng với điều kiện được cung cấp.
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean hasSessions(long classId) {
        return jdbcTemplate.queryForObject("SELECT EXISTS(SELECT 1 FROM class_sessions WHERE class_id = ?)",
                Boolean.class, classId);
    }

    /**
     * Tạo mới dữ liệu JdbcYogaClassDaoImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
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

    /**
     * Cập nhật dữ liệu JdbcYogaClassDaoImpl và các liên kết nghiệp vụ tương ứng.
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     */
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

    /**
     * Loại bỏ dữ liệu JdbcYogaClassDaoImpl theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    @Override
    public void softDelete(long id) {
        int changed = jdbcTemplate.update("""
                UPDATE classes SET deleted_at = CURRENT_TIMESTAMP
                WHERE id = ? AND deleted_at IS NULL
                  /**
                   * Kiểm tra ràng buộc JdbcYogaClassDaoImpl tương ứng với điều kiện được cung cấp.
                   * @param id mã định danh của đối tượng
                   * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                   */
                  AND NOT EXISTS (SELECT 1 FROM registrations r WHERE r.class_id = classes.id)
                  AND NOT EXISTS (SELECT 1 FROM class_sessions s WHERE s.class_id = classes.id)
                """, id);
        if (changed != 1) {
            throw new IllegalStateException("Lớp đã có đăng ký/buổi học hoặc không còn hoạt động, không thể xóa.");
        }
    }

    /**
     * Thực hiện thao tác bind trong phạm vi trách nhiệm của JdbcYogaClassDaoImpl.
     * @param statement giá trị statement phục vụ thao tác
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     * @throws java.sql.SQLException khi không thể hoàn thành thao tác theo hợp đồng của phương thức
     */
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

    /**
     * Thực hiện thao tác weekdayCsv trong phạm vi trách nhiệm của JdbcYogaClassDaoImpl.
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private static String weekdayCsv(YogaClass yogaClass) {
        return yogaClass.getWeekdays().stream().sorted().map(String::valueOf).collect(Collectors.joining(","));
    }
}
