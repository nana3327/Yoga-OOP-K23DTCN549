package com.yoga.dao.impl;

import com.yoga.dao.CustomerDao;
import com.yoga.entity.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/** DAO học viên, dùng câu lệnh chuẩn bị và RowMapper tường minh. */
@Repository
public class JdbcCustomerDaoImpl implements CustomerDao {
    private static final RowMapper<Customer> CUSTOMER_ROW_MAPPER = (rs, rowNum) ->
            new Customer(rs.getLong("id"), rs.getString("name"), rs.getString("email"),
                    rs.getString("phone"), rs.getDate("birthday").toLocalDate(),
                    rs.getString("gender"), rs.getString("address"));
    private static final String COLUMNS = "id, name, email, phone, birthday, gender, address";

    private final JdbcTemplate jdbcTemplate;

    public JdbcCustomerDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Customer> search(String keyword) {
        String term = keyword == null ? "" : keyword.trim();
        String like = "%" + term + "%";
        return jdbcTemplate.query("SELECT " + COLUMNS + """
                FROM customers
                WHERE deleted_at IS NULL
                  AND (? = '' OR name LIKE ? OR email LIKE ? OR phone LIKE ?)
                ORDER BY name, id
                """, CUSTOMER_ROW_MAPPER, term, like, like, like);
    }

    @Override
    public Optional<Customer> findActiveById(long id) {
        return jdbcTemplate.query("SELECT " + COLUMNS
                + " FROM customers WHERE id = ? AND deleted_at IS NULL", CUSTOMER_ROW_MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public boolean existsEmail(String email, Long exceptId) {
        if (exceptId == null) {
            return jdbcTemplate.queryForObject("""
                    SELECT EXISTS(SELECT 1 FROM customers WHERE LOWER(email) = LOWER(?) AND deleted_at IS NULL)
                    """, Boolean.class, email);
        }
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM customers
                    WHERE LOWER(email) = LOWER(?) AND deleted_at IS NULL AND id <> ?)
                """, Boolean.class, email, exceptId);
    }

    @Override
    public boolean existsPhone(String phone, Long exceptId) {
        if (exceptId == null) {
            return jdbcTemplate.queryForObject("""
                    SELECT EXISTS(SELECT 1 FROM customers WHERE phone = ? AND deleted_at IS NULL)
                    """, Boolean.class, phone);
        }
        return jdbcTemplate.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM customers WHERE phone = ? AND deleted_at IS NULL AND id <> ?)
                """, Boolean.class, phone, exceptId);
    }

    @Override
    public long insert(Customer customer) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO customers (name, phone, email, birthday, gender, address)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            bind(statement, customer);
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) throw new IllegalStateException("Không nhận được mã học viên mới.");
        return keyHolder.getKey().longValue();
    }

    @Override
    public void update(Customer customer) {
        int changed = jdbcTemplate.update("""
                UPDATE customers SET name = ?, phone = ?, email = ?, birthday = ?, gender = ?, address = ?
                WHERE id = ? AND deleted_at IS NULL
                """, customer.getFullName(), customer.getPhone(), customer.getEmail(),
                java.sql.Date.valueOf(customer.getBirthday()), customer.getGender(), customer.getAddress(),
                customer.getId());
        if (changed != 1) throw new IllegalStateException("Hồ sơ học viên không còn hoạt động.");
    }

    @Override
    public void softDelete(long id) {
        int changed = jdbcTemplate.update("""
                UPDATE customers SET deleted_at = CURRENT_TIMESTAMP
                WHERE id = ? AND deleted_at IS NULL
                """, id);
        if (changed != 1) throw new IllegalStateException("Không thể lưu trữ hồ sơ học viên.");
    }

    private static void bind(PreparedStatement statement, Customer customer) throws java.sql.SQLException {
        statement.setString(1, customer.getFullName());
        statement.setString(2, customer.getPhone());
        statement.setString(3, customer.getEmail());
        statement.setDate(4, java.sql.Date.valueOf(customer.getBirthday()));
        statement.setString(5, customer.getGender());
        statement.setString(6, customer.getAddress());
    }
}
