package com.yoga.controller.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Điều hướng trang đăng nhập; việc xác thực do Spring Security xử lý. */
@Controller
public class AuthController {
    /**
     * Thực hiện thao tác login trong phạm vi trách nhiệm của AuthController.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }
}
