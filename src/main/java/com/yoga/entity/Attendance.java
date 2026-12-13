package com.yoga.entity;

import com.yoga.enums.AttendanceStatus;

import java.time.LocalDateTime;

/**
 * Kết quả có mặt của học viên trong một ClassSession cụ thể.
 */
public final class Attendance {
    private final Long id;
    private final Long registrationId;
    private final Long sessionId;
    private final AttendanceStatus status;
    private final String note;
    private final LocalDateTime markedAt;

    /**
     * Tạo bản ghi điểm danh.
     *
     * @param id mã điểm danh
     * @param registrationId mã đăng ký
     * @param sessionId mã buổi học
     * @param status trạng thái chuyên cần
     * @param note ghi chú
     * @param markedAt thời điểm ghi
     */
    public Attendance(Long id, Long registrationId, Long sessionId, AttendanceStatus status,
                      String note, LocalDateTime markedAt) {
        this.id = id;
        this.registrationId = registrationId;
        this.sessionId = sessionId;
        this.status = status;
        this.note = note;
        this.markedAt = markedAt;
    }

    /** @return mã điểm danh */
    public Long getId() { return id; }
    /** @return mã đăng ký */
    public Long getRegistrationId() { return registrationId; }
    /** @return mã buổi */
    public Long getSessionId() { return sessionId; }
    /** @return trạng thái */
    public AttendanceStatus getStatus() { return status; }
    /** @return ghi chú */
    public String getNote() { return note; }
    /** @return thời điểm ghi */
    public LocalDateTime getMarkedAt() { return markedAt; }
}
