package com.yoga.dao;

import com.yoga.dto.AttendanceHistory;
import com.yoga.dto.AttendanceRosterRow;
import com.yoga.enums.AttendanceStatus;

import java.util.List;

/** Hợp đồng ghi nhận chuyên cần và báo cáo điểm danh. */
public interface AttendanceDao {
    List<AttendanceRosterRow> findRosterForSession(long sessionId);

    List<AttendanceHistory> findHistoryForCustomer(long customerId);

    void upsert(long registrationId, long sessionId, AttendanceStatus status, String note, long markedBy);
}
