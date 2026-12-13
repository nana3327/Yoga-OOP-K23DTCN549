package com.yoga.service;

import com.yoga.entity.ClassReview;

import java.util.List;

/** Hợp đồng nghiệp vụ đánh giá lớp học. */
public interface ClassReviewService {
    void submit(String username, long classId, int rating, String comment);

    List<ClassReview> forClass(long classId);
}
