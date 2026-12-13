package com.yoga.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/**
 * Lớp Yoga do một giảng viên phụ trách theo lịch tuần và khung giờ.
 */
public final class YogaClass {
    private final Long id;
    private final Long teacherId;
    private final String name;
    private final Set<Integer> weekdays;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final int capacity;
    private final BigDecimal monthlyPrice;
    private final String location;
    private final String description;
    private final int confirmedCount;

    /**
     * Tạo mô hình lớp học.
     *
     * @param id mã lớp
     * @param teacherId mã giảng viên
     * @param name tên lớp
     * @param weekdays tập ngày trong tuần theo {@link java.time.DayOfWeek#getValue()}
     * @param startTime giờ bắt đầu
     * @param endTime giờ kết thúc
     * @param startDate ngày bắt đầu
     * @param endDate ngày kết thúc
     * @param capacity sức chứa tối đa
     * @param monthlyPrice học phí tháng
     * @param location địa điểm
     * @param description mô tả
     * @param confirmedCount số đơn đã duyệt
     */
    public YogaClass(Long id, Long teacherId, String name, Set<Integer> weekdays, LocalTime startTime,
                     LocalTime endTime, LocalDate startDate, LocalDate endDate, int capacity,
                     BigDecimal monthlyPrice, String location, String description, int confirmedCount) {
        this.id = id;
        this.teacherId = teacherId;
        this.name = name;
        this.weekdays = Set.copyOf(weekdays);
        this.startTime = startTime;
        this.endTime = endTime;
        this.startDate = startDate;
        this.endDate = endDate;
        this.capacity = capacity;
        this.monthlyPrice = monthlyPrice;
        this.location = location;
        this.description = description;
        this.confirmedCount = confirmedCount;
    }

    /** @return mã lớp */
    public Long getId() { return id; }
    /** @return mã giảng viên phụ trách */
    public Long getTeacherId() { return teacherId; }
    /** @return tên lớp */
    public String getName() { return name; }
    /** @return ngày học trong tuần */
    public Set<Integer> getWeekdays() { return weekdays; }
    /** @return giờ bắt đầu */
    public LocalTime getStartTime() { return startTime; }
    /** @return giờ kết thúc */
    public LocalTime getEndTime() { return endTime; }
    /** @return ngày khai giảng */
    public LocalDate getStartDate() { return startDate; }
    /** @return ngày kết thúc */
    public LocalDate getEndDate() { return endDate; }
    /** @return sức chứa */
    public int getCapacity() { return capacity; }
    /** @return học phí tháng */
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    /** @return địa điểm */
    public String getLocation() { return location; }
    /** @return mô tả */
    public String getDescription() { return description; }
    /** @return số đăng ký đã duyệt */
    public int getConfirmedCount() { return confirmedCount; }
    /** @return số chỗ còn lại, không nhỏ hơn 0 */
    public int getAvailableSlots() { return Math.max(0, capacity - confirmedCount); }
}
