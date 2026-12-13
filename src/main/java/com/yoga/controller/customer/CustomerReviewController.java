package com.yoga.controller.customer;

import com.yoga.exception.BusinessRuleException;
import com.yoga.service.ClassReviewService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Nhận đánh giá lớp từ học viên đã tham dự buổi học hoàn tất. */
@Controller
@Validated
@RequestMapping("/customer/reviews")
public class CustomerReviewController {
    private final ClassReviewService classReviewService;

    /**
     * Khởi tạo CustomerReviewController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param classReviewService giá trị classReviewService phục vụ thao tác
     */
    public CustomerReviewController(ClassReviewService classReviewService) {
        this.classReviewService = classReviewService;
    }

    /**
     * Tiếp nhận đề nghị chấm công, kiểm tra buổi thuộc phân công và thời gian thực tế hợp lệ.
     * @param authentication thông tin người dùng đã xác thực
     * @param classId giá trị classId phục vụ thao tác
     * @param rating giá trị rating phục vụ thao tác
     * @param comment giá trị comment phục vụ thao tác
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping
    public String submit(Authentication authentication, @RequestParam long classId,
                         @RequestParam @Min(1) @Max(5) int rating,
                         @RequestParam(required = false) @Size(max = 2000) String comment,
                         RedirectAttributes redirectAttributes) {
        try {
            classReviewService.submit(authentication.getName(), classId, rating, comment);
            redirectAttributes.addFlashAttribute("success", "Cảm ơn bạn đã chia sẻ trải nghiệm.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/classes/" + classId;
    }
}
