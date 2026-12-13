package com.yoga.service.impl;

import com.yoga.dao.ClassReviewDao;
import com.yoga.dao.UserDao;
import com.yoga.entity.ClassReview;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.ClassReviewService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Chỉ cho phép học viên đánh giá lớp sau khi đã tham dự buổi hoàn thành. */
@Service
public class ClassReviewServiceImpl implements ClassReviewService {
    private final ClassReviewDao reviewDao;
    private final UserDao userDao;

    /**
     * Khởi tạo ClassReviewServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param reviewDao giá trị reviewDao phục vụ thao tác
     * @param userDao giá trị userDao phục vụ thao tác
     */
    public ClassReviewServiceImpl(ClassReviewDao reviewDao, UserDao userDao) {
        this.reviewDao = reviewDao;
        this.userDao = userDao;
    }

    /**
     * Tiếp nhận đề nghị chấm công, kiểm tra buổi thuộc phân công và thời gian thực tế hợp lệ.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param classId giá trị classId phục vụ thao tác
     * @param rating giá trị rating phục vụ thao tác
     * @param comment giá trị comment phục vụ thao tác
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER')")
    public void submit(String username, long classId, int rating, String comment) {
        User customer = customerAccount(username);
        if (rating < 1 || rating > 5) {
            throw new BusinessRuleException("Điểm đánh giá cần nằm trong khoảng 1 đến 5.");
        }
        if (comment != null && comment.length() > 2000) {
            throw new BusinessRuleException("Nội dung đánh giá tối đa 2.000 ký tự.");
        }
        if (!reviewDao.canReview(customer.getCustomerId(), classId)) {
            throw new BusinessRuleException("Bạn cần tham dự ít nhất một buổi hoàn thành trước khi đánh giá.");
        }
        if (reviewDao.hasReviewed(customer.getCustomerId(), classId)) {
            throw new BusinessRuleException("Bạn đã gửi đánh giá cho lớp này.");
        }
        reviewDao.insert(new ClassReview(null, customer.getCustomerId(), classId, rating,
                comment == null ? null : comment.trim(), LocalDateTime.now()));
    }

    /**
     * Thực hiện thao tác forClass trong phạm vi trách nhiệm của ClassReviewServiceImpl.
     * @param classId giá trị classId phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    public List<ClassReview> forClass(long classId) {
        return reviewDao.findForClass(classId);
    }

    /**
     * Thực hiện thao tác customerAccount trong phạm vi trách nhiệm của ClassReviewServiceImpl.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private User customerAccount(String username) {
        User user = userDao.findActiveByIdentifier(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản học viên."));
        if (user.getRole() != Role.CUSTOMER || user.getCustomerId() == null) {
            throw new BusinessRuleException("Tài khoản không liên kết hồ sơ học viên.");
        }
        return user;
    }
}
