package com.yoga.dao;

import com.yoga.entity.ClassReview;

import java.util.List;

/** Hợp đồng đánh giá lớp học. */
public interface ClassReviewDao {
    boolean canReview(long customerId, long classId);

    boolean hasReviewed(long customerId, long classId);

    void insert(ClassReview review);

    List<ClassReview> findForClass(long classId);

    List<ClassReview> findForTeacher(long teacherId);
}
