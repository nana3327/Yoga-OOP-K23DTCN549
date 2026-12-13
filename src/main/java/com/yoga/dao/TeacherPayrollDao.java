package com.yoga.dao;

import com.yoga.entity.TeacherPayroll;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Hợp đồng tạo và thanh toán bảng lương kỳ. */
public interface TeacherPayrollDao {
    long insert(long teacherId, LocalDate start, LocalDate end, int minutes, java.math.BigDecimal amount);

    List<TeacherPayroll> findAll(Long teacherId);

    Optional<TeacherPayroll> findById(long id);

    void markPaid(long id);
}
