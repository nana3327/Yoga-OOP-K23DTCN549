package com.yoga.controller.teacher;

import com.yoga.dto.TeacherWorkLogForm;
import com.yoga.exception.BusinessRuleException;
import com.yoga.service.TeacherWorkLogService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Nhận đề nghị chấm công của giảng viên, chỉ cho buổi thuộc tài khoản hiện hành. */
@Controller
@RequestMapping("/teacher/work-logs")
public class TeacherWorkLogController {
    private final TeacherWorkLogService workLogService;

    /**
     * Khởi tạo TeacherWorkLogController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param workLogService giá trị workLogService phục vụ thao tác
     */
    public TeacherWorkLogController(TeacherWorkLogService workLogService) {
        this.workLogService = workLogService;
    }

    /**
     * Tiếp nhận đề nghị chấm công, kiểm tra buổi thuộc phân công và thời gian thực tế hợp lệ.
     * @param sessionId mã buổi học
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @param errors kết quả validation của biểu mẫu
     * @param authentication thông tin người dùng đã xác thực
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/sessions/{sessionId}")
    public String submit(@PathVariable long sessionId, @Valid TeacherWorkLogForm form,
                         BindingResult errors, Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        if (errors.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Dữ liệu chấm công chưa hợp lệ.");
            return "redirect:/teacher/dashboard";
        }
        try {
            if (!Long.valueOf(sessionId).equals(form.getSessionId())) {
                throw new BusinessRuleException("Mã buổi học không khớp.");
            }
            workLogService.submit(authentication.getName(), sessionId, form.getActualStart(),
                    form.getActualEnd(), form.getNote());
            redirectAttributes.addFlashAttribute("success", "Đã gửi đề nghị chấm công để quản trị viên duyệt.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/teacher/dashboard";
    }
}
