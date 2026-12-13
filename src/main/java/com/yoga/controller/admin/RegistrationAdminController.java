package com.yoga.controller.admin;

import com.yoga.exception.BusinessRuleException;
import com.yoga.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Duyệt/từ chối yêu cầu tham gia lớp của học viên. */
@Controller
@RequestMapping("/admin/registrations")
public class RegistrationAdminController {
    private final RegistrationService registrationService;

    /**
     * Khởi tạo RegistrationAdminController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param registrationService giá trị registrationService phục vụ thao tác
     */
    public RegistrationAdminController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    /**
     * Truy vấn dữ liệu RegistrationAdminController theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("registrations", registrationService.summariesAll());
        return "admin/registrations/list";
    }

    /**
     * Duyệt bản ghi công đang chờ, tính số phút và số tiền theo đơn giá tại thời điểm chấm công.
     * @param id mã định danh của đối tượng
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            registrationService.approve(id);
            redirectAttributes.addFlashAttribute("success", "Đã xác nhận đăng ký.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/registrations";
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
            registrationService.reject(id);
            redirectAttributes.addFlashAttribute("success", "Đã từ chối yêu cầu.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/registrations";
    }
}
