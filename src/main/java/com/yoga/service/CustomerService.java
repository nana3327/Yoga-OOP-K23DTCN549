package com.yoga.service;

import com.yoga.dto.CustomerRegistrationForm;
import com.yoga.dto.CustomerForm;
import com.yoga.entity.Customer;

import java.util.List;

/** Hợp đồng nghiệp vụ hồ sơ học viên và đăng ký tài khoản. */
public interface CustomerService {
    /**
     * Tạo mới dữ liệu CustomerService sau khi kiểm tra các điều kiện đầu vào.
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long register(CustomerRegistrationForm form);

    /**
     * Truy vấn dữ liệu CustomerService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Customer> search(String keyword);

    /**
     * Truy vấn dữ liệu CustomerService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    Customer findById(long id);

    /**
     * Cập nhật dữ liệu CustomerService và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     */
    void update(long id, CustomerForm form);

    /**
     * Loại bỏ dữ liệu CustomerService theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    void delete(long id);
}
