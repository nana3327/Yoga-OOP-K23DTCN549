package com.yoga.entity;

import com.yoga.enums.SessionStatus;

import java.time.LocalDateTime;

/**
 * Một buổi học đã được lập lịch cụ thể cho lớp và giảng viên.
 */
public final class ClassSession {
    private final Long id;
    private final Long classId;
    private final Long teacherId;
    private final LocalDateTime startsAt;
    private final LocalDateTime endsAt;
    private final SessionStatus status;

    /**
     * Khởi tạo buổi học.
     *
     * @param id mã buổi học
     * @param classId mã lớp
     * @param teacherId mã giảng viên snapshot
     * @param startsAt thời điểm bắt đầu
     * @param endsAt thời điểm kết thúc
     * @param status trạng thái buổi
     */
    public ClassSession(Long id, Long classId, Long teacherId, LocalDateTime startsAt,
                        LocalDateTime endsAt, SessionStatus status) {
        this.id = id;
        this.classId = classId;
        this.teacherId = teacherId;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.status = status;
    }

    /** @return mã buổi */
    public Long getId() { return id; }
    /** @return mã lớp */
    public Long getClassId() { return classId; }
    /** @return mã giảng viên được giao cho buổi */
    public Long getTeacherId() { return teacherId; }
    /** @return thời điểm bắt đầu */
    public LocalDateTime getStartsAt() { return startsAt; }
    /** @return thời điểm kết thúc */
    public LocalDateTime getEndsAt() { return endsAt; }
    /** @return trạng thái */
    public SessionStatus getStatus() { return status; }
}
