package com.yoga.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Form tạo đồng thời hồ sơ và tài khoản đăng nhập giảng viên. */
public class TeacherCreateForm extends TeacherForm {
    @NotBlank(message = "Vui lòng nhập tên đăng nhập.")
    @Size(min = 4, max = 100, message = "Tên đăng nhập cần từ 4 đến 100 ký tự.")
    @Pattern(regexp = "[A-Za-z0-9._-]+", message = "Tên đăng nhập chỉ dùng chữ, số, dấu chấm, gạch ngang.")
    private String username;

    @NotBlank(message = "Vui lòng đặt mật khẩu ban đầu.")
    @Size(min = 10, max = 72, message = "Mật khẩu cần từ 10 đến 72 ký tự.")
    private String initialPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getInitialPassword() { return initialPassword; }
    public void setInitialPassword(String initialPassword) { this.initialPassword = initialPassword; }
}
