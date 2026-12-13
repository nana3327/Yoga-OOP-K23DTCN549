package com.yoga.controller.error;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Trang lỗi thân thiện cho các tình huống 403/404/500. */
@Controller
@RequestMapping("/error")
public class ErrorController implements org.springframework.boot.web.servlet.error.ErrorController {
    /**
     * Xử lý endpoint lỗi nội bộ của Spring Boot và ánh xạ về template dùng chung.
     * Không đưa chi tiết exception hoặc thông tin nhạy cảm ra giao diện.
     *
     * @param request request chứa mã trạng thái do servlet container chuyển tiếp
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return template {@code error/error}
     */
    @RequestMapping
    public String error(HttpServletRequest request, Model model) {
        Object statusAttribute = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = statusAttribute instanceof Integer value ? value : 500;
        model.addAttribute("status", status);
        model.addAttribute("message", messageFor(status));
        return "error/error";
    }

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

    /**
     * Chọn thông báo an toàn, dễ hiểu theo mã HTTP.
     *
     * @param status mã trạng thái HTTP
     * @return thông báo dành cho người dùng cuối
     */
    private static String messageFor(int status) {
        return switch (status) {
            case 403 -> "Bạn không có quyền truy cập chức năng này.";
            case 404 -> "Không tìm thấy trang bạn cần.";
            default -> "Hệ thống đang gặp lỗi. Vui lòng thử lại sau.";
        };
    }
}
