package com.yoga.util;

import com.yoga.entity.YogaClass;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/**
 * Quy tắc thuần để xác thực và so sánh lịch lặp trong tuần.
 */
public final class ScheduleRules {
    private ScheduleRules() { }

    /**
     * Kiểm tra hai lịch có giao ngày hiệu lực, thứ học và khung giờ hay không.
     *
     * @param teacherDays ngày trong tuần của lịch mới (1=Thứ Hai)
     * @param start giờ bắt đầu lịch mới
     * @param end giờ kết thúc lịch mới
     * @param from ngày đầu hiệu lực
     * @param to ngày cuối hiệu lực
     * @param existing lớp cần so sánh
     * @return true nếu có ít nhất một buổi bị chồng
     */
    public static boolean overlaps(Set<Integer> teacherDays, LocalTime start, LocalTime end,
                                   LocalDate from, LocalDate to, YogaClass existing) {
        boolean dateOverlap = !from.isAfter(existing.getEndDate()) && !to.isBefore(existing.getStartDate());
        boolean dayOverlap = teacherDays.stream().anyMatch(existing.getWeekdays()::contains);
        boolean timeOverlap = start.isBefore(existing.getEndTime()) && end.isAfter(existing.getStartTime());
        return dateOverlap && dayOverlap && timeOverlap;
    }

    /**
     * Xác nhận dữ liệu lịch cơ bản hợp lệ trước khi lưu.
     *
     * @param days ngày học trong tuần
     * @param start giờ bắt đầu
     * @param end giờ kết thúc
     * @param from ngày bắt đầu
     * @param to ngày kết thúc
     * @throws IllegalArgumentException nếu một trường không hợp lệ
     */
    public static void validate(Set<Integer> days, LocalTime start, LocalTime end,
                                LocalDate from, LocalDate to) {
        if (days == null || days.isEmpty() || days.stream().anyMatch(day -> day < 1 || day > 7)) {
            throw new IllegalArgumentException("Hãy chọn ít nhất một ngày học hợp lệ.");
        }
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Giờ kết thúc phải sau giờ bắt đầu.");
        }
        if (from == null || to == null || to.isBefore(from)) {
            throw new IllegalArgumentException("Khoảng ngày của lớp không hợp lệ.");
        }
    }
}
