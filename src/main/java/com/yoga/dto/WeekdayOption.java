package com.yoga.dto;

import java.util.List;

/** Nhãn tiếng Việt cho quy ước ngày trong tuần dùng trong schema lớp học. */
public record WeekdayOption(int number, String label) {
    /**
     * Truy vấn dữ liệu WeekdayOption theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    public static List<WeekdayOption> all() {
        return List.of(new WeekdayOption(1, "Thứ Hai"), new WeekdayOption(2, "Thứ Ba"),
                new WeekdayOption(3, "Thứ Tư"), new WeekdayOption(4, "Thứ Năm"),
                new WeekdayOption(5, "Thứ Sáu"), new WeekdayOption(6, "Thứ Bảy"),
                new WeekdayOption(7, "Chủ nhật"));
    }
}
