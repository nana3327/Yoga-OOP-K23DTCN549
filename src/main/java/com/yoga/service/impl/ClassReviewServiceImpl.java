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

    public ClassReviewServiceImpl(ClassReviewDao reviewDao, UserDao userDao) {
        this.reviewDao = reviewDao;
        this.userDao = userDao;
    }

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

    @Override
    @Transactional(readOnly = true)
    public List<ClassReview> forClass(long classId) {
        return reviewDao.findForClass(classId);
    }

    private User customerAccount(String username) {
        User user = userDao.findActiveByIdentifier(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản học viên."));
        if (user.getRole() != Role.CUSTOMER || user.getCustomerId() == null) {
            throw new BusinessRuleException("Tài khoản không liên kết hồ sơ học viên.");
        }
        return user;
    }
}
