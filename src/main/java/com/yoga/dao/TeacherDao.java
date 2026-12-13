package com.yoga.dao;

import com.yoga.entity.Teacher;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Hợp đồng truy cập hồ sơ giảng viên. */
public interface TeacherDao {
    List<Teacher> search(String keyword);

    List<Teacher> findPublicProfiles();

    Optional<Teacher> findActiveById(long id);

    boolean existsEmail(String email, Long exceptId);

    boolean existsPhone(String phone, Long exceptId);

    boolean hasCurrentClasses(long teacherId);

    boolean lockActiveTeacher(long teacherId);

    long insert(Teacher teacher);

    void update(Teacher teacher);

    void softDelete(long teacherId);

    Map<Long, Integer> assignedClassCounts(Collection<Long> teacherIds);
}
