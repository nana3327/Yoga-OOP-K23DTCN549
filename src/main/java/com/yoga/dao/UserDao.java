package com.yoga.dao;

import com.yoga.entity.User;

import java.util.Optional;

/** Hợp đồng truy xuất thông tin tài khoản cho Spring Security và nghiệp vụ. */
public interface UserDao {
    /**
     * Truy vấn dữ liệu UserDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param identifier giá trị identifier phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<User> findActiveByIdentifier(String identifier);

    /**
     * Tạo mới dữ liệu UserDao sau khi kiểm tra các điều kiện đầu vào.
     * @param user giá trị user phục vụ thao tác
     */
    void insert(User user);

    /**
     * Cập nhật thuộc tính TeacherAccountActive của đối tượng UserDao.
     * @param teacherId mã giảng viên
     * @param active giá trị active phục vụ thao tác
     */
    void setTeacherAccountActive(long teacherId, boolean active);

    /**
     * Cập nhật dữ liệu UserDao và các liên kết nghiệp vụ tương ứng.
     * @param teacherId mã giảng viên
     * @param email email cần kiểm tra hoặc lưu
     */
    void updateTeacherAccountEmail(long teacherId, String email);

    /**
     * Kiểm tra ràng buộc UserDao tương ứng với điều kiện được cung cấp.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean existsUsername(String username);

    /**
     * Kiểm tra ràng buộc UserDao tương ứng với điều kiện được cung cấp.
     * @param email email cần kiểm tra hoặc lưu
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean existsEmail(String email);

    /**
     * Cập nhật thuộc tính CustomerAccountActive của đối tượng UserDao.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param active giá trị active phục vụ thao tác
     */
    void setCustomerAccountActive(long customerId, boolean active);

    /**
     * Cập nhật dữ liệu UserDao và các liên kết nghiệp vụ tương ứng.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param email email cần kiểm tra hoặc lưu
     */
    void updateCustomerAccountEmail(long customerId, String email);
}
