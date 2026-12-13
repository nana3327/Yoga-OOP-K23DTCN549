package com.yoga.dao;

import com.yoga.entity.ClassSession;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất các buổi học cụ thể được sinh từ lịch lớp. */
public interface ClassSessionDao {
    /**
     * Truy vấn dữ liệu ClassSessionDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<ClassSession> findById(long id);

    /**
     * Truy vấn dữ liệu ClassSessionDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param classId giá trị classId phục vụ thao tác
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<ClassSession> findSessions(Long classId, Long teacherId);

    /**
     * Tạo mới dữ liệu ClassSessionDao sau khi kiểm tra các điều kiện đầu vào.
     * @param sessions giá trị sessions phục vụ thao tác
     */
    void insertBatch(List<ClassSession> sessions);

    /**
     * Tổng hợp số liệu ClassSessionDao phục vụ báo cáo và kiểm tra nghiệp vụ.
     * @param teacherId mã giảng viên
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long completedMinutes(long teacherId);

    /**
     * Cập nhật dữ liệu ClassSessionDao và các liên kết nghiệp vụ tương ứng.
     * @param sessionId mã buổi học
     * @param status trạng thái nghiệp vụ cần áp dụng
     */
    void updateStatus(long sessionId, com.yoga.enums.SessionStatus status);
}
