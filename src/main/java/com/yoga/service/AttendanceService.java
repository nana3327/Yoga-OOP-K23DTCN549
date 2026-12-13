package com.yoga.service;

import com.yoga.dto.AttendanceRosterRow;
import com.yoga.dto.AttendanceHistory;

import java.util.List;

/** Hợp đồng điểm danh và theo dõi lịch sử chuyên cần. */
public interface AttendanceService {
    List<AttendanceRosterRow> rosterForTeacher(String username, long sessionId);

    void markForTeacher(String username, long sessionId, long registrationId,
                        com.yoga.enums.AttendanceStatus status, String note);

    void completeSession(String username, long sessionId);

    List<AttendanceHistory> historyForCustomer(String username);
}
