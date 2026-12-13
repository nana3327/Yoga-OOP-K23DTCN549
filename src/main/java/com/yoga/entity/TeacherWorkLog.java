package com.yoga.entity;

import com.yoga.enums.WorkLogStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Thời gian làm việc của giảng viên, tách biệt hoàn toàn với điểm danh học viên.
 */
public final class TeacherWorkLog {
    private final Long id;
    private final Long teacherId;
    private final Long sessionId;
    private final LocalDateTime actualStart;
    private final LocalDateTime actualEnd;
    private final int approvedMinutes;
    private final BigDecimal hourlyRateSnapshot;
    private final BigDecimal amount;
    private final WorkLogStatus status;
    private final String note;

    /**
     * Tạo bản ghi công.
     *
     * @param id mã bản ghi
     * @param teacherId mã giảng viên
     * @param sessionId mã buổi dạy
     * @param actualStart giờ bắt đầu thực tế
     * @param actualEnd giờ kết thúc thực tế
     * @param approvedMinutes số phút được duyệt
     * @param hourlyRateSnapshot đơn giá đã chốt tại thời điểm ghi công
     * @param amount tiền công đã tính bằng BigDecimal
     * @param status trạng thái duyệt
     */
    public TeacherWorkLog(Long id, Long teacherId, Long sessionId, LocalDateTime actualStart,
                          LocalDateTime actualEnd, int approvedMinutes, BigDecimal hourlyRateSnapshot,
                          BigDecimal amount, WorkLogStatus status, String note) {
        this.id = id;
        this.teacherId = teacherId;
        this.sessionId = sessionId;
        this.actualStart = actualStart;
        this.actualEnd = actualEnd;
        this.approvedMinutes = approvedMinutes;
        this.hourlyRateSnapshot = hourlyRateSnapshot;
        this.amount = amount;
        this.status = status;
        this.note = note;
    }

    /** @return mã công */
    public Long getId() { return id; }
    /** @return mã giảng viên */
    public Long getTeacherId() { return teacherId; }
    /** @return mã buổi dạy */
    public Long getSessionId() { return sessionId; }
    /** @return giờ bắt đầu thực tế */
    public LocalDateTime getActualStart() { return actualStart; }
    /** @return giờ kết thúc thực tế */
    public LocalDateTime getActualEnd() { return actualEnd; }
    /** @return số phút đã duyệt */
    public int getApprovedMinutes() { return approvedMinutes; }
    /** @return đơn giá giờ snapshot */
    public BigDecimal getHourlyRateSnapshot() { return hourlyRateSnapshot; }
    /** @return số tiền công */
    public BigDecimal getAmount() { return amount; }
    /** @return trạng thái */
    public WorkLogStatus getStatus() { return status; }
    /** @return ghi chú của giảng viên, nếu có */
    public String getNote() { return note; }
}
