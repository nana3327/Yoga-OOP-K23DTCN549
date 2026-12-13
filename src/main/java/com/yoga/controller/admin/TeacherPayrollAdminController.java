package com.yoga.controller.admin;

import com.yoga.exception.BusinessRuleException;
import com.yoga.service.TeacherPayrollService;
import com.yoga.service.TeacherService;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** Tạo kỳ lương và ghi nhận thanh toán bằng các thao tác POST có CSRF. */
@Controller
@Validated
@RequestMapping("/admin/payrolls")
public class TeacherPayrollAdminController {
    private final TeacherPayrollService payrollService;
    private final TeacherService teacherService;

    /**
     * Khởi tạo TeacherPayrollAdminController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param payrollService giá trị payrollService phục vụ thao tác
     * @param teacherService giá trị teacherService phục vụ thao tác
     */
    public TeacherPayrollAdminController(TeacherPayrollService payrollService, TeacherService teacherService) {
        this.payrollService = payrollService;
        this.teacherService = teacherService;
    }

    /**
     * Truy vấn dữ liệu TeacherPayrollAdminController theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("payrolls", payrollService.allForAdmin());
        model.addAttribute("teachers", teacherService.search(""));
        model.addAttribute("start", LocalDate.now().withDayOfMonth(1));
        model.addAttribute("end", LocalDate.now());
        return "admin/payrolls";
    }

    /**
     * Tổng hợp các bản ghi công đã duyệt trong kỳ và tạo bảng lương, bảo đảm không tính trùng.
     * @param teacherId mã giảng viên
     * @param start ngày hoặc thời điểm bắt đầu
     * @param end ngày hoặc thời điểm kết thúc
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping
    public String generate(@RequestParam @NotNull Long teacherId,
                           @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                           @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                           RedirectAttributes redirectAttributes) {
        try {
            payrollService.generate(teacherId, start, end);
            redirectAttributes.addFlashAttribute("success", "Đã tổng hợp bảng lương từ giờ công đã duyệt.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/payrolls";
    }

    /**
     * Thực hiện thao tác paid trong phạm vi trách nhiệm của TeacherPayrollAdminController.
     * @param id mã định danh của đối tượng
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}/paid")
    public String paid(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            payrollService.markPaid(id);
            redirectAttributes.addFlashAttribute("success", "Đã ghi nhận thanh toán bảng lương.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/payrolls";
    }
}
