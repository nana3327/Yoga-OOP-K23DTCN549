package com.yoga.service;

import com.yoga.entity.TeacherPayroll;

import java.time.LocalDate;
import java.util.List;

/** Hợp đồng tổng hợp, duyệt thanh toán và xem bảng lương. */
public interface TeacherPayrollService {
    /**
     * Truy vấn dữ liệu TeacherPayrollService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<TeacherPayroll> allForAdmin();

    /**
     * Lấy dữ liệu thuộc đúng hồ sơ giảng viên liên kết với tài khoản đăng nhập.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<TeacherPayroll> forTeacher(String username);

    /**
     * Tổng hợp các bản ghi công đã duyệt trong kỳ và tạo bảng lương, bảo đảm không tính trùng.
     * @param teacherId mã giảng viên
     * @param start ngày hoặc thời điểm bắt đầu
     * @param end ngày hoặc thời điểm kết thúc
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long generate(long teacherId, LocalDate start, LocalDate end);

    /**
     * Ghi nhận bảng lương đã thanh toán và đồng bộ trạng thái các bản ghi công liên quan.
     * @param payrollId mã bảng lương
     */
    void markPaid(long payrollId);
}
