package com.yoga.dao;

import com.yoga.entity.Customer;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất hồ sơ học viên. */
public interface CustomerDao {
    /**
     * Truy vấn dữ liệu CustomerDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Customer> search(String keyword);

    /**
     * Truy vấn dữ liệu CustomerDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<Customer> findActiveById(long id);

    /**
     * Kiểm tra ràng buộc CustomerDao tương ứng với điều kiện được cung cấp.
     * @param email email cần kiểm tra hoặc lưu
     * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean existsEmail(String email, Long exceptId);

    /**
     * Kiểm tra ràng buộc CustomerDao tương ứng với điều kiện được cung cấp.
     * @param phone số điện thoại cần kiểm tra hoặc lưu
     * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean existsPhone(String phone, Long exceptId);

    /**
     * Tạo mới dữ liệu CustomerDao sau khi kiểm tra các điều kiện đầu vào.
     * @param customer giá trị customer phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long insert(Customer customer);

    /**
     * Cập nhật dữ liệu CustomerDao và các liên kết nghiệp vụ tương ứng.
     * @param customer giá trị customer phục vụ thao tác
     */
    void update(Customer customer);

    /**
     * Loại bỏ dữ liệu CustomerDao theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    void softDelete(long id);
}
