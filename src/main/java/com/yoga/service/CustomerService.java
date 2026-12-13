package com.yoga.service;

import com.yoga.dto.CustomerRegistrationForm;
import com.yoga.dto.CustomerForm;
import com.yoga.entity.Customer;

import java.util.List;

/** Hợp đồng nghiệp vụ hồ sơ học viên và đăng ký tài khoản. */
public interface CustomerService {
    long register(CustomerRegistrationForm form);

    List<Customer> search(String keyword);

    Customer findById(long id);

    void update(long id, CustomerForm form);

    void delete(long id);
}
