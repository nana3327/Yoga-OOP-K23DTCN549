package com.yoga.service;

import com.yoga.entity.Registration;
import com.yoga.dto.RegistrationSummary;

import java.util.List;

/** Hợp đồng đăng ký, duyệt và hủy lớp học. */
public interface RegistrationService {
    List<Registration> listForCurrentCustomer(String username);

    List<Registration> listAll();

    List<RegistrationSummary> summariesForCurrentCustomer(String username);

    List<RegistrationSummary> summariesAll();

    long register(String username, long classId, int packageMonths);

    void approve(long registrationId);

    void reject(long registrationId);

    void cancel(String username, long registrationId);
}
