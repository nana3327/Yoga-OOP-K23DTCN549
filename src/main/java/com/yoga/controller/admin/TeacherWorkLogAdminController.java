package com.yoga.controller.admin;

import com.yoga.exception.BusinessRuleException;
import com.yoga.service.TeacherWorkLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản trị viên duyệt hoặc từ chối các đề nghị chấm công. */
@Controller
@RequestMapping("/admin/work-logs")
public class TeacherWorkLogAdminController {
    private final TeacherWorkLogService workLogService;

    /**
     * Khởi tạo TeacherWorkLogAdminController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param workLogService giá trị workLogService phục vụ thao tác
     */
    public TeacherWorkLogAdminController(TeacherWorkLogService workLogService) {
        this.workLogService = workLogService;
    }

    /**
     * Truy vấn dữ liệu TeacherWorkLogAdminController theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("workLogs", workLogService.pendingForAdmin());
        return "admin/work-logs";
    }

    /**
     * Duyệt bản ghi công đang chờ, tính số phút và số tiền theo đơn giá tại thời điểm chấm công.
     * @param id mã định danh của đối tượng
     * @param authentication thông tin người dùng đã xác thực
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable long id, org.springframework.security.core.Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        try {
            workLogService.approve(authentication.getName(), id);
            redirectAttributes.addFlashAttribute("success", "Đã duyệt giờ công.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/work-logs";
    }

    /**
     * Từ chối bản ghi công đang chờ và đưa giá trị công, tiền về không.
     * @param id mã định danh của đối tượng
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            workLogService.reject(id);
            redirectAttributes.addFlashAttribute("success", "Đã từ chối đề nghị chấm công.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/work-logs";
    }
}
