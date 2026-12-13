package com.yoga.dao;

import com.yoga.entity.ClassReview;

import java.util.List;

/** Hợp đồng đánh giá lớp học. */
public interface ClassReviewDao {
    /**
     * Kiểm tra ràng buộc ClassReviewDao tương ứng với điều kiện được cung cấp.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean canReview(long customerId, long classId);

    /**
     * Kiểm tra ràng buộc ClassReviewDao tương ứng với điều kiện được cung cấp.
     * @param customerId giá trị customerId phục vụ thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean hasReviewed(long customerId, long classId);

    /**
     * Tạo mới dữ liệu ClassReviewDao sau khi kiểm tra các điều kiện đầu vào.
     * @param review giá trị review phục vụ thao tác
     */
    void insert(ClassReview review);

    /**
     * Truy vấn dữ liệu ClassReviewDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param classId giá trị classId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<ClassReview> findForClass(long classId);

    /**
     * Truy vấn dữ liệu ClassReviewDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<ClassReview> findForTeacher(long teacherId);
}
