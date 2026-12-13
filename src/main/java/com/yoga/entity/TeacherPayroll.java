package com.yoga.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Bảng lương tổng hợp theo giảng viên và kỳ, chỉ tính công đã duyệt.
 */
public final class TeacherPayroll {
    private final Long id;
    private final Long teacherId;
    private final LocalDate periodStart;
    private final LocalDate periodEnd;
    private final int approvedMinutes;
    private final BigDecimal totalAmount;
    private final String status;

    /**
     * Tạo bản ghi tổng hợp lương.
     *
     * @param id mã bảng lương
     * @param teacherId mã giảng viên
     * @param periodStart ngày đầu kỳ
     * @param periodEnd ngày cuối kỳ
     * @param approvedMinutes tổng phút công đã duyệt
     * @param totalAmount tổng tiền
     * @param status trạng thái bảng lương
     */
    public TeacherPayroll(Long id, Long teacherId, LocalDate periodStart, LocalDate periodEnd,
                         int approvedMinutes, BigDecimal totalAmount, String status) {
        this.id = id;
        this.teacherId = teacherId;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.approvedMinutes = approvedMinutes;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    /** @return mã bảng lương */
    public Long getId() { return id; }
    /** @return mã giảng viên */
    public Long getTeacherId() { return teacherId; }
    /** @return ngày đầu kỳ */
    public LocalDate getPeriodStart() { return periodStart; }
    /** @return ngày cuối kỳ */
    public LocalDate getPeriodEnd() { return periodEnd; }
    /** @return số phút đã duyệt */
    public int getApprovedMinutes() { return approvedMinutes; }
    /** @return tổng lương */
    public BigDecimal getTotalAmount() { return totalAmount; }
    /** @return trạng thái */
    public String getStatus() { return status; }
}
