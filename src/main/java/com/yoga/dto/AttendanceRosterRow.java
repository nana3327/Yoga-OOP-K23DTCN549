package com.yoga.dto;

/** Một dòng danh sách lớp và trạng thái điểm danh của buổi học. */
public record AttendanceRosterRow(long registrationId, long customerId, String customerName,
                                  String phone, String status, String note) {
}
