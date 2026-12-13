package com.yoga.service;

import com.yoga.dto.ClassForm;
import com.yoga.entity.YogaClass;

import java.util.List;

/** Hợp đồng nghiệp vụ lớp học, lịch phân công và buổi dạy. */
public interface ClassService {
    List<YogaClass> listPublic();

    List<YogaClass> listAdmin();

    List<YogaClass> listForTeacher(long teacherId);

    YogaClass findById(long id);

    long create(ClassForm form);

    void update(long id, ClassForm form);

    void delete(long id);
}
