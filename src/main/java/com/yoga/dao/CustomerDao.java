package com.yoga.dao;

import com.yoga.entity.Customer;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất hồ sơ học viên. */
public interface CustomerDao {
    List<Customer> search(String keyword);

    Optional<Customer> findActiveById(long id);

    boolean existsEmail(String email, Long exceptId);

    boolean existsPhone(String phone, Long exceptId);

    long insert(Customer customer);

    void update(Customer customer);

    void softDelete(long id);
}
