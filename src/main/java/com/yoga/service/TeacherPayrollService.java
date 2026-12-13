package com.yoga.service;

import com.yoga.entity.TeacherPayroll;

import java.time.LocalDate;
import java.util.List;

/** Hợp đồng tổng hợp, duyệt thanh toán và xem bảng lương. */
public interface TeacherPayrollService {
    List<TeacherPayroll> allForAdmin();

    List<TeacherPayroll> forTeacher(String username);

    long generate(long teacherId, LocalDate start, LocalDate end);

    void markPaid(long payrollId);
}
