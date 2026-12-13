package com.yoga.service;

import com.yoga.entity.TeacherWorkLog;

import java.util.List;

/** Hợp đồng chấm công và phê duyệt giờ dạy. */
public interface TeacherWorkLogService {
    /**
     * Lấy dữ liệu thuộc đúng hồ sơ giảng viên liên kết với tài khoản đăng nhập.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<TeacherWorkLog> forTeacher(String username);

    /**
     * Lấy các bản ghi công đang chờ quản trị viên xét duyệt.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<TeacherWorkLog> pendingForAdmin();

    /**
     * Tiếp nhận đề nghị chấm công, kiểm tra buổi thuộc phân công và thời gian thực tế hợp lệ.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     * @param actualStart thời điểm bắt đầu giảng dạy thực tế
     * @param actualEnd thời điểm kết thúc giảng dạy thực tế
     * @param note ghi chú nghiệp vụ, có thể để trống
     */
    void submit(String username, long sessionId, java.time.LocalDateTime actualStart,
                java.time.LocalDateTime actualEnd, String note);

    /**
     * Duyệt bản ghi công đang chờ, tính số phút và số tiền theo đơn giá tại thời điểm chấm công.
     * @param adminUsername tên đăng nhập quản trị viên duyệt
     * @param workLogId mã bản ghi chấm công
     */
    void approve(String adminUsername, long workLogId);

    /**
     * Từ chối bản ghi công đang chờ và đưa giá trị công, tiền về không.
     * @param workLogId mã bản ghi chấm công
     */
    void reject(long workLogId);
}
