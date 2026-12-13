package com.yoga.dao;

import com.yoga.entity.ClassSession;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất các buổi học cụ thể được sinh từ lịch lớp. */
public interface ClassSessionDao {
    Optional<ClassSession> findById(long id);

    List<ClassSession> findSessions(Long classId, Long teacherId);

    void insertBatch(List<ClassSession> sessions);

    long completedMinutes(long teacherId);

    void updateStatus(long sessionId, com.yoga.enums.SessionStatus status);
}
