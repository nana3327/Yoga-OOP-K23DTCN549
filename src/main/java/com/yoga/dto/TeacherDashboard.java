package com.yoga.dto;

import com.yoga.entity.ClassReview;
import com.yoga.entity.ClassSession;
import com.yoga.entity.Teacher;
import com.yoga.entity.TeacherPayroll;
import com.yoga.entity.TeacherWorkLog;
import com.yoga.entity.YogaClass;

import java.util.List;

/** Dữ liệu một màn hình dashboard giảng viên, tổng hợp từ các bảng liên quan. */
public record TeacherDashboard(Teacher teacher, List<YogaClass> classes, List<ClassSession> sessions,
                               List<ClassReview> reviews, long completedMinutes,
                               List<TeacherWorkLog> workLogs, List<TeacherPayroll> payrolls) {
}
