package com.yoga.dao;

import com.yoga.entity.YogaClass;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất lớp học, sức chứa và lịch phân công. */
public interface YogaClassDao {
    List<YogaClass> findAll(Long teacherId, boolean includeFull);

    Optional<YogaClass> findById(long id);

    Optional<YogaClass> lockById(long id);

    boolean hasActiveRegistrations(long classId);

    boolean hasSessions(long classId);

    long insert(YogaClass yogaClass);

    void update(YogaClass yogaClass);

    void softDelete(long id);
}
