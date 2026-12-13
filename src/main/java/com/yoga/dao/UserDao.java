package com.yoga.dao;

import com.yoga.entity.User;

import java.util.Optional;

/** Hợp đồng truy xuất thông tin tài khoản cho Spring Security và nghiệp vụ. */
public interface UserDao {
    Optional<User> findActiveByIdentifier(String identifier);

    void insert(User user);

    void setTeacherAccountActive(long teacherId, boolean active);

    void updateTeacherAccountEmail(long teacherId, String email);

    boolean existsUsername(String username);

    boolean existsEmail(String email);

    void setCustomerAccountActive(long customerId, boolean active);

    void updateCustomerAccountEmail(long customerId, String email);
}
