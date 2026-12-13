package com.yoga.service;

import com.yoga.dto.TeacherCreateForm;
import com.yoga.dto.TeacherForm;
import com.yoga.entity.Teacher;

import java.util.List;
import java.util.Map;

/** Hợp đồng nghiệp vụ cho quản lý hồ sơ và tài khoản giảng viên. */
public interface TeacherService {
    List<Teacher> search(String keyword);

    List<Teacher> findPublicProfiles();

    Teacher findById(long teacherId);

    Map<Long, Integer> assignedClassCounts(List<Teacher> teachers);

    long create(TeacherCreateForm form);

    void update(long teacherId, TeacherForm form);

    void delete(long teacherId);
}
