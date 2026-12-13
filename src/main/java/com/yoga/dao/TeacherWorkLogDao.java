package com.yoga.dao;

import com.yoga.entity.TeacherWorkLog;
import com.yoga.enums.WorkLogStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Hợp đồng ghi nhận, duyệt và tổng hợp thời gian làm việc của giảng viên. */
public interface TeacherWorkLogDao {
    /**
     * Tạo mới dữ liệu TeacherWorkLogDao sau khi kiểm tra các điều kiện đầu vào.
     * @param teacherId mã giảng viên
     * @param sessionId mã buổi học
     * @param actualStart thời điểm bắt đầu giảng dạy thực tế
     * @param actualEnd thời điểm kết thúc giảng dạy thực tế
     * @param hourlyRate giá trị hourlyRate phục vụ thao tác
     * @param note ghi chú nghiệp vụ, có thể để trống
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long insertPending(long teacherId, long sessionId, LocalDateTime actualStart,
                       LocalDateTime actualEnd, java.math.BigDecimal hourlyRate, String note);

    /**
     * Truy vấn dữ liệu TeacherWorkLogDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<TeacherWorkLog> findById(long id);

    /**
     * Truy vấn dữ liệu TeacherWorkLogDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<TeacherWorkLog> findForTeacher(long teacherId);

    /**
     * Truy vấn dữ liệu TeacherWorkLogDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<TeacherWorkLog> findPending();

    /**
     * Cập nhật dữ liệu TeacherWorkLogDao và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param status trạng thái nghiệp vụ cần áp dụng
     * @param approvedMinutes giá trị approvedMinutes phục vụ thao tác
     * @param amount giá trị amount phục vụ thao tác
     * @param approvedBy giá trị approvedBy phục vụ thao tác
     */
    void updateApproval(long id, WorkLogStatus status, int approvedMinutes,
                        java.math.BigDecimal amount, Long approvedBy);

    /**
     * Thực hiện thao tác lockApprovedLogs trong phạm vi trách nhiệm của TeacherWorkLogDao.
     * @param teacherId mã giảng viên
     * @param start ngày hoặc thời điểm bắt đầu
     * @param end ngày hoặc thời điểm kết thúc
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Long> lockApprovedLogs(long teacherId, LocalDate start, LocalDate end);

    /**
     * Tổng hợp số liệu TeacherWorkLogDao phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @param logIds giá trị logIds phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    WorkLogTotals summarizeLogs(List<Long> logIds);

    /**
     * Cập nhật dữ liệu TeacherWorkLogDao và các liên kết nghiệp vụ tương ứng.
     * @param logIds giá trị logIds phục vụ thao tác
     * @param payrollId mã bảng lương
     */
    void attachToPayroll(List<Long> logIds, long payrollId);

    /**
     * Thực hiện thao tác markPayrollLogsPaid trong phạm vi trách nhiệm của TeacherWorkLogDao.
     * @param payrollId mã bảng lương
     */
    void markPayrollLogsPaid(long payrollId);
}
