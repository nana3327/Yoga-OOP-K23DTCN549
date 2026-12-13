package com.yoga.dao;

import com.yoga.entity.Registration;
import com.yoga.enums.RegistrationStatus;
import com.yoga.dto.RegistrationSummary;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất đơn đăng ký lớp học. */
public interface RegistrationDao {
    List<Registration> findAll(Long customerId);

    List<RegistrationSummary> findSummaries(Long customerId);

    Optional<Registration> findById(long id);

    boolean hasActiveRegistration(long customerId, long classId);

    long insert(Registration registration);

    void updateStatus(long id, RegistrationStatus status);
}
