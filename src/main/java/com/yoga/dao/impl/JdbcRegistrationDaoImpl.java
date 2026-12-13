package com.yoga.dao.impl;

import com.yoga.dao.RegistrationDao;
import com.yoga.dto.RegistrationSummary;
import com.yoga.entity.Registration;
import com.yoga.enums.RegistrationStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/** DAO đăng ký lớp, các thay đổi trạng thái sử dụng enum và câu lệnh tham số. */
@Repository
public class JdbcRegistrationDaoImpl implements RegistrationDao {
    private static final RowMapper<Registration> REGISTRATION_ROW_MAPPER = (rs, rowNum) -> {
        Timestamp created = rs.getTimestamp("created_at");
        return new Registration(rs.getLong("id"), rs.getLong("customer_id"), rs.getLong("class_id"),
                rs.getInt("package_months"), rs.getBigDecimal("discount_percent"),
                rs.getBigDecimal("final_price"), RegistrationStatus.valueOf(rs.getString("status")),
                created == null ? null : created.toLocalDateTime());
    };
    private static final String COLUMNS =
            "id, customer_id, class_id, package_months, discount_percent, final_price, status, created_at";

    private final JdbcTemplate jdbcTemplate;

    public JdbcRegistrationDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Registration> findAll(Long customerId) {
        String sql = "SELECT " + COLUMNS + " FROM registrations WHERE deleted_at IS NULL"
                + (customerId == null ? "" : " AND customer_id = ?") + " ORDER BY created_at DESC, id DESC";
        return customerId == null
                ? jdbcTemplate.query(sql, REGISTRATION_ROW_MAPPER)
                : jdbcTemplate.query(sql, REGISTRATION_ROW_MAPPER, customerId);
    }

    @Override
    public List<RegistrationSummary> findSummaries(Long customerId) {
        String sql = """
                SELECT r.id, c.name AS customer_name, cl.name AS class_name, r.package_months,
                       r.final_price, r.status, r.created_at
                FROM registrations r
                JOIN customers c ON c.id = r.customer_id
                JOIN classes cl ON cl.id = r.class_id
                WHERE r.deleted_at IS NULL
                """ + (customerId == null ? "" : " AND r.customer_id = ?")
                + " ORDER BY r.created_at DESC, r.id DESC";
        org.springframework.jdbc.core.RowMapper<RegistrationSummary> mapper = (rs, rowNum) -> {
            Timestamp created = rs.getTimestamp("created_at");
            return new RegistrationSummary(rs.getLong("id"), rs.getString("customer_name"),
                    rs.getString("class_name"), rs.getInt("package_months"),
                    rs.getBigDecimal("final_price"), rs.getString("status"),
                    created == null ? null : created.toLocalDateTime());
        };
        return customerId == null ? jdbcTemplate.query(sql, mapper)
                : jdbcTemplate.query(sql, mapper, customerId);
    }

    @Override
    public Optional<Registration> findById(long id) {
        return jdbcTemplate.query("SELECT " + COLUMNS
                + " FROM registrations WHERE id = ? AND deleted_at IS NULL",
                REGISTRATION_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public boolean hasActiveRegistration(long customerId, long classId) {
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM registrations
                    WHERE customer_id = ? AND class_id = ? AND status IN ('PENDING','CONFIRMED')
                      AND deleted_at IS NULL)
                """, Boolean.class, customerId, classId);
    }

    @Override
    public long insert(Registration registration) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO registrations
                        (customer_id, class_id, package_months, discount_percent, final_price, status)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, registration.getCustomerId());
            statement.setLong(2, registration.getClassId());
            statement.setInt(3, registration.getPackageMonths());
            statement.setBigDecimal(4, registration.getDiscountPercent());
            statement.setBigDecimal(5, registration.getFinalPrice());
            statement.setString(6, registration.getStatus().name());
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) throw new IllegalStateException("Không nhận được mã đăng ký.");
        return keyHolder.getKey().longValue();
    }

    @Override
    public void updateStatus(long id, RegistrationStatus status) {
        int changed = jdbcTemplate.update("""
                UPDATE registrations SET status = ? WHERE id = ? AND deleted_at IS NULL
                """, status.name(), id);
        if (changed != 1) throw new IllegalStateException("Đơn đăng ký đã thay đổi hoặc không còn hoạt động.");
    }
}
