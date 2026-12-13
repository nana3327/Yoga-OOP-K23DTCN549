package com.yoga.dto;

import java.time.LocalDateTime;

/** Một buổi và trạng thái chuyên cần của học viên. */
public record AttendanceHistory(String className, LocalDateTime startsAt, String status, String note) {
}
