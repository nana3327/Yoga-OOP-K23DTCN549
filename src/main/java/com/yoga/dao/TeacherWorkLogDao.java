package com.yoga.dao;

import com.yoga.entity.TeacherWorkLog;
import com.yoga.enums.WorkLogStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Hợp đồng ghi nhận, duyệt và tổng hợp thời gian làm việc của giảng viên. */
public interface TeacherWorkLogDao {
    long insertPending(long teacherId, long sessionId, LocalDateTime actualStart,
                       LocalDateTime actualEnd, java.math.BigDecimal hourlyRate, String note);

    Optional<TeacherWorkLog> findById(long id);

    List<TeacherWorkLog> findForTeacher(long teacherId);

    List<TeacherWorkLog> findPending();

    void updateApproval(long id, WorkLogStatus status, int approvedMinutes,
                        java.math.BigDecimal amount, Long approvedBy);

    List<Long> lockApprovedLogs(long teacherId, LocalDate start, LocalDate end);

    WorkLogTotals summarizeLogs(List<Long> logIds);

    void attachToPayroll(List<Long> logIds, long payrollId);

    void markPayrollLogsPaid(long payrollId);
}
