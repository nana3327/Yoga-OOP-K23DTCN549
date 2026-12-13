package com.yoga.dao;

import com.yoga.entity.TeacherPayroll;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Hợp đồng tạo và thanh toán bảng lương kỳ. */
public interface TeacherPayrollDao {
    /**
     * Tạo mới dữ liệu TeacherPayrollDao sau khi kiểm tra các điều kiện đầu vào.
     * @param teacherId mã giảng viên
     * @param start ngày hoặc thời điểm bắt đầu
     * @param end ngày hoặc thời điểm kết thúc
     * @param minutes giá trị minutes phục vụ thao tác
     * @param amount giá trị amount phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long insert(long teacherId, LocalDate start, LocalDate end, int minutes, java.math.BigDecimal amount);

    /**
     * Truy vấn dữ liệu TeacherPayrollDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<TeacherPayroll> findAll(Long teacherId);

    /**
     * Truy vấn dữ liệu TeacherPayrollDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<TeacherPayroll> findById(long id);

    /**
     * Ghi nhận bảng lương đã thanh toán và đồng bộ trạng thái các bản ghi công liên quan.
     * @param id mã định danh của đối tượng
     */
    void markPaid(long id);
}
