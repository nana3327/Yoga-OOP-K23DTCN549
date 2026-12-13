package com.yoga.controller.error;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Trang lỗi thân thiện cho các tình huống 403/404/500. */
@Controller
@RequestMapping("/error")
public class ErrorController {
    /**
     * Thực hiện thao tác forbidden trong phạm vi trách nhiệm của ErrorController.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/403")
    public String forbidden(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("message", "Bạn không có quyền truy cập chức năng này.");
        return "error/error";
    }

    /**
     * Thực hiện thao tác notFound trong phạm vi trách nhiệm của ErrorController.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/404")
    public String notFound(Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", "Không tìm thấy trang bạn cần.");
        return "error/error";
    }

    /**
     * Thực hiện thao tác serverError trong phạm vi trách nhiệm của ErrorController.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/500")
    public String serverError(Model model) {
        model.addAttribute("status", 500);
        model.addAttribute("message", "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.");
        return "error/error";
    }
}
