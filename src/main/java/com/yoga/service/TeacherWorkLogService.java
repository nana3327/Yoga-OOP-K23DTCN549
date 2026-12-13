package com.yoga.service;

import com.yoga.entity.TeacherWorkLog;

import java.util.List;

/** Hợp đồng chấm công và phê duyệt giờ dạy. */
public interface TeacherWorkLogService {
    List<TeacherWorkLog> forTeacher(String username);

    List<TeacherWorkLog> pendingForAdmin();

    void submit(String username, long sessionId, java.time.LocalDateTime actualStart,
                java.time.LocalDateTime actualEnd, String note);

    void approve(String adminUsername, long workLogId);

    void reject(long workLogId);
}
