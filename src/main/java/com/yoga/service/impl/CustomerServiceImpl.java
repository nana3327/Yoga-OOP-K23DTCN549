package com.yoga.service.impl;

import com.yoga.dao.CustomerDao;
import com.yoga.dao.UserDao;
import com.yoga.dto.CustomerRegistrationForm;
import com.yoga.dto.CustomerForm;
import com.yoga.entity.Customer;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.CustomerService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Tạo hồ sơ học viên và tài khoản BCrypt nguyên tử. */
@Service
public class CustomerServiceImpl implements CustomerService {
    private final CustomerDao customerDao;
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    /**
     * Khởi tạo CustomerServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param customerDao giá trị customerDao phục vụ thao tác
     * @param userDao giá trị userDao phục vụ thao tác
     * @param passwordEncoder giá trị passwordEncoder phục vụ thao tác
     */
    public CustomerServiceImpl(CustomerDao customerDao, UserDao userDao, PasswordEncoder passwordEncoder) {
        this.customerDao = customerDao;
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Tạo mới dữ liệu CustomerServiceImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return mã định danh hoặc giá trị số đã tính được
     */
    @Override
    @Transactional
    public long register(CustomerRegistrationForm form) {
        String email = form.getEmail().trim();
        String username = form.getUsername().trim();
        if (customerDao.existsEmail(email, null) || userDao.existsEmail(email)) {
            throw new BusinessRuleException("Email này đã được sử dụng.");
        }
        if (customerDao.existsPhone(form.getPhone().trim(), null)) {
            throw new BusinessRuleException("Số điện thoại này đã được sử dụng.");
        }
        if (userDao.existsUsername(username)) {
            throw new BusinessRuleException("Tên đăng nhập này đã được sử dụng.");
        }
        Customer customer = new Customer(null, form.getFullName().trim(), email, form.getPhone().trim(),
                form.getBirthday(), form.getGender(), form.getAddress() == null ? null : form.getAddress().trim());
        long customerId = customerDao.insert(customer);
        userDao.insert(new User(null, username, email, passwordEncoder.encode(form.getPassword()),
                Role.CUSTOMER, customerId, null, true));
        form.setPassword(null);
        return customerId;
    }

    /**
     * Truy vấn dữ liệu CustomerServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Customer> search(String keyword) {
        return customerDao.search(keyword);
    }

    /**
     * Truy vấn dữ liệu CustomerServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Customer findById(long id) {
        return customerDao.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ học viên."));
    }

    /**
     * Cập nhật dữ liệu CustomerServiceImpl và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void update(long id, CustomerForm form) {
        if (customerDao.findActiveById(id).isEmpty()) {
            throw new ResourceNotFoundException("Không tìm thấy hồ sơ học viên.");
        }
        String email = form.getEmail().trim();
        if (customerDao.existsEmail(email, id) || userDao.existsEmail(email)) {
            User linkedAccount = userDao.findActiveByIdentifier(email).orElse(null);
            if (linkedAccount == null || !idEquals(linkedAccount.getCustomerId(), id)) {
                throw new BusinessRuleException("Email này đã được sử dụng.");
            }
        }
        if (customerDao.existsPhone(form.getPhone().trim(), id)) {
            throw new BusinessRuleException("Số điện thoại này đã được sử dụng.");
        }
        customerDao.update(new Customer(id, form.getFullName().trim(), email, form.getPhone().trim(),
                form.getBirthday(), form.getGender(), form.getAddress() == null ? null : form.getAddress().trim()));
        userDao.updateCustomerAccountEmail(id, email);
    }

    /**
     * Loại bỏ dữ liệu CustomerServiceImpl theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        if (customerDao.findActiveById(id).isEmpty()) {
            throw new ResourceNotFoundException("Không tìm thấy hồ sơ học viên.");
        }
        customerDao.softDelete(id);
        userDao.setCustomerAccountActive(id, false);
    }

    /**
     * Thực hiện thao tác idEquals trong phạm vi trách nhiệm của CustomerServiceImpl.
     * @param actual giá trị actual phục vụ thao tác
     * @param expected giá trị expected phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    private static boolean idEquals(Long actual, long expected) {
        return actual != null && actual == expected;
    }
}
