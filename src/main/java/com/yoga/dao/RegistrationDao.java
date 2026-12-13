package com.yoga.dao;

import com.yoga.entity.Registration;
import com.yoga.enums.RegistrationStatus;
import com.yoga.dto.RegistrationSummary;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất đơn đăng ký lớp học. */
public interface RegistrationDao {
    /**
     * Truy vấn dữ liệu RegistrationDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param customerId giá trị customerId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Registration> findAll(Long customerId);

    /**
     * Truy vấn dữ liệu RegistrationDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param customerId giá trị customerId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<RegistrationSummary> findSummaries(Long customerId);

    /**
     * Truy vấn dữ liệu RegistrationDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<Registration> findById(long id);

    /**
     * Kiểm tra ràng buộc RegistrationDao tương ứng với điều kiện được cung cấp.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean hasActiveRegistration(long customerId, long classId);

    /**
     * Tạo mới dữ liệu RegistrationDao sau khi kiểm tra các điều kiện đầu vào.
     * @param registration giá trị registration phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long insert(Registration registration);

    /**
     * Cập nhật dữ liệu RegistrationDao và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param status trạng thái nghiệp vụ cần áp dụng
     */
    void updateStatus(long id, RegistrationStatus status);
}
