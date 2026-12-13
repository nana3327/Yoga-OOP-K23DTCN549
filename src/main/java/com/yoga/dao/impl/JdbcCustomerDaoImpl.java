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

    /**
     * Khởi tạo JdbcCustomerDaoImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param jdbcTemplate giá trị jdbcTemplate phục vụ thao tác
     */
    public JdbcCustomerDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Truy vấn dữ liệu JdbcCustomerDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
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

    /**
     * Truy vấn dữ liệu JdbcCustomerDaoImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    public Optional<Customer> findActiveById(long id) {
        return jdbcTemplate.query("SELECT " + COLUMNS
                + " FROM customers WHERE id = ? AND deleted_at IS NULL", CUSTOMER_ROW_MAPPER, id)
                .stream().findFirst();
    }

    /**
     * Kiểm tra ràng buộc JdbcCustomerDaoImpl tương ứng với điều kiện được cung cấp.
     * @param email email cần kiểm tra hoặc lưu
     * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean existsEmail(String email, Long exceptId) {
        if (exceptId == null) {
            return jdbcTemplate.queryForObject("""
                    /**
                     * Kiểm tra ràng buộc JdbcCustomerDaoImpl tương ứng với điều kiện được cung cấp.
                     * @param class giá trị class phục vụ thao tác
                     * @param email email cần kiểm tra hoặc lưu
                     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                     */
                    SELECT EXISTS(SELECT 1 FROM customers WHERE LOWER(email) = LOWER(?) AND deleted_at IS NULL)
                    """, Boolean.class, email);
        }
        return jdbcTemplate.queryForObject("""
                /**
                 * Kiểm tra ràng buộc JdbcCustomerDaoImpl tương ứng với điều kiện được cung cấp.
                 * @param class giá trị class phục vụ thao tác
                 * @param email email cần kiểm tra hoặc lưu
                 * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                SELECT EXISTS(SELECT 1 FROM customers
                    WHERE LOWER(email) = LOWER(?) AND deleted_at IS NULL AND id <> ?)
                """, Boolean.class, email, exceptId);
    }

    /**
     * Kiểm tra ràng buộc JdbcCustomerDaoImpl tương ứng với điều kiện được cung cấp.
     * @param phone số điện thoại cần kiểm tra hoặc lưu
     * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    @Override
    public boolean existsPhone(String phone, Long exceptId) {
        if (exceptId == null) {
            return jdbcTemplate.queryForObject("""
                    /**
                     * Kiểm tra ràng buộc JdbcCustomerDaoImpl tương ứng với điều kiện được cung cấp.
                     * @param class giá trị class phục vụ thao tác
                     * @param phone số điện thoại cần kiểm tra hoặc lưu
                     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                     */
                    SELECT EXISTS(SELECT 1 FROM customers WHERE phone = ? AND deleted_at IS NULL)
                    """, Boolean.class, phone);
        }
        return jdbcTemplate.queryForObject("""
                /**
                 * Kiểm tra ràng buộc JdbcCustomerDaoImpl tương ứng với điều kiện được cung cấp.
                 * @param class giá trị class phục vụ thao tác
                 * @param phone số điện thoại cần kiểm tra hoặc lưu
                 * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
                 * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                 */
                SELECT EXISTS(SELECT 1 FROM customers WHERE phone = ? AND deleted_at IS NULL AND id <> ?)
                """, Boolean.class, phone, exceptId);
    }

    /**
     * Tạo mới dữ liệu JdbcCustomerDaoImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param customer giá trị customer phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    @Override
    public long insert(Customer customer) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    /**
                     * Thực hiện thao tác customers trong phạm vi trách nhiệm của JdbcCustomerDaoImpl.
                     * @param name giá trị name phục vụ thao tác
                     * @param phone số điện thoại cần kiểm tra hoặc lưu
                     * @param email email cần kiểm tra hoặc lưu
                     * @param birthday giá trị birthday phục vụ thao tác
                     * @param gender giá trị gender phục vụ thao tác
                     * @param RETURN_GENERATED_KEYS giá trị RETURN_GENERATED_KEYS phục vụ thao tác
                     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
                     */
                    INSERT INTO customers (name, phone, email, birthday, gender, address)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            bind(statement, customer);
            return statement;
        }, keyHolder);
        if (keyHolder.getKey() == null) throw new IllegalStateException("Không nhận được mã học viên mới.");
        return keyHolder.getKey().longValue();
    }

    /**
     * Cập nhật dữ liệu JdbcCustomerDaoImpl và các liên kết nghiệp vụ tương ứng.
     * @param customer giá trị customer phục vụ thao tác
     */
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

    /**
     * Loại bỏ dữ liệu JdbcCustomerDaoImpl theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    @Override
    public void softDelete(long id) {
        int changed = jdbcTemplate.update("""
                UPDATE customers SET deleted_at = CURRENT_TIMESTAMP
                WHERE id = ? AND deleted_at IS NULL
                """, id);
        if (changed != 1) throw new IllegalStateException("Không thể lưu trữ hồ sơ học viên.");
    }

    /**
     * Thực hiện thao tác bind trong phạm vi trách nhiệm của JdbcCustomerDaoImpl.
     * @param statement giá trị statement phục vụ thao tác
     * @param customer giá trị customer phục vụ thao tác
     * @throws java.sql.SQLException khi không thể hoàn thành thao tác theo hợp đồng của phương thức
     */
    private static void bind(PreparedStatement statement, Customer customer) throws java.sql.SQLException {
        statement.setString(1, customer.getFullName());
        statement.setString(2, customer.getPhone());
        statement.setString(3, customer.getEmail());
        statement.setDate(4, java.sql.Date.valueOf(customer.getBirthday()));
        statement.setString(5, customer.getGender());
        statement.setString(6, customer.getAddress());
    }
}
