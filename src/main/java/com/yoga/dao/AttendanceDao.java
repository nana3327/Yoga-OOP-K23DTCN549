package com.yoga.dao;

import com.yoga.dto.AttendanceHistory;
import com.yoga.dto.AttendanceRosterRow;
import com.yoga.enums.AttendanceStatus;

import java.util.List;

/** Hợp đồng ghi nhận chuyên cần và báo cáo điểm danh. */
public interface AttendanceDao {
    /**
     * Truy vấn dữ liệu AttendanceDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param sessionId mã buổi học
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<AttendanceRosterRow> findRosterForSession(long sessionId);

    /**
     * Truy vấn dữ liệu AttendanceDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param customerId giá trị customerId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<AttendanceHistory> findHistoryForCustomer(long customerId);

    /**
     * Thực hiện thao tác upsert trong phạm vi trách nhiệm của AttendanceDao.
     * @param registrationId mã đăng ký lớp
     * @param sessionId mã buổi học
     * @param status trạng thái nghiệp vụ cần áp dụng
     * @param note ghi chú nghiệp vụ, có thể để trống
     * @param markedBy giá trị markedBy phục vụ thao tác
     */
    void upsert(long registrationId, long sessionId, AttendanceStatus status, String note, long markedBy);
}
