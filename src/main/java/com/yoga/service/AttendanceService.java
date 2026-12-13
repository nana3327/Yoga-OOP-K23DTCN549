package com.yoga.service;

import com.yoga.dto.AttendanceRosterRow;
import com.yoga.dto.AttendanceHistory;

import java.util.List;

/** Hợp đồng điểm danh và theo dõi lịch sử chuyên cần. */
public interface AttendanceService {
    /**
     * Thực hiện thao tác rosterForTeacher trong phạm vi trách nhiệm của AttendanceService.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<AttendanceRosterRow> rosterForTeacher(String username, long sessionId);

    /**
     * Thực hiện thao tác markForTeacher trong phạm vi trách nhiệm của AttendanceService.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     * @param registrationId mã đăng ký lớp
     * @param status trạng thái nghiệp vụ cần áp dụng
     * @param note ghi chú nghiệp vụ, có thể để trống
     */
    void markForTeacher(String username, long sessionId, long registrationId,
                        com.yoga.enums.AttendanceStatus status, String note);

    /**
     * Thực hiện thao tác completeSession trong phạm vi trách nhiệm của AttendanceService.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     */
    void completeSession(String username, long sessionId);

    /**
     * Thực hiện thao tác historyForCustomer trong phạm vi trách nhiệm của AttendanceService.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<AttendanceHistory> historyForCustomer(String username);
}
