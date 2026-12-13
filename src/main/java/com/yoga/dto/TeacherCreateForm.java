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

    /**
     * Trả về thuộc tính Username của đối tượng.
     * @return giá trị getUsername hiện tại
     */
    public String getUsername() { return username; }
    /**
     * Cập nhật thuộc tính Username sau khi dữ liệu được binding.
     * @param username giá trị username cần sử dụng
     */
    public void setUsername(String username) { this.username = username; }
    /**
     * Trả về thuộc tính InitialPassword của đối tượng.
     * @return giá trị getInitialPassword hiện tại
     */
    public String getInitialPassword() { return initialPassword; }
    /**
     * Cập nhật thuộc tính InitialPassword sau khi dữ liệu được binding.
     * @param initialPassword giá trị initialPassword cần sử dụng
     */
    public void setInitialPassword(String initialPassword) { this.initialPassword = initialPassword; }
}
