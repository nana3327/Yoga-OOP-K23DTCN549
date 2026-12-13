package com.yoga.service;

import com.yoga.entity.ClassReview;

import java.util.List;

/** Hợp đồng nghiệp vụ đánh giá lớp học. */
public interface ClassReviewService {
    /**
     * Tiếp nhận đề nghị chấm công, kiểm tra buổi thuộc phân công và thời gian thực tế hợp lệ.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @param rating giá trị rating phục vụ thao tác
     * @param comment giá trị comment phục vụ thao tác
     */
    void submit(String username, long classId, int rating, String comment);

    /**
     * Thực hiện thao tác forClass trong phạm vi trách nhiệm của ClassReviewService.
     * @param classId giá trị classId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<ClassReview> forClass(long classId);
}
