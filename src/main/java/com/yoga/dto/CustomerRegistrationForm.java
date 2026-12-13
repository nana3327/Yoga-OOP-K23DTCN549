package com.yoga.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Form đăng ký học viên và tài khoản CUSTOMER. */
public class CustomerRegistrationForm {
    @NotBlank(message = "Vui lòng nhập họ tên.") @Size(max = 100, message = "Họ tên tối đa 100 ký tự.")
    private String fullName;
    @NotBlank(message = "Vui lòng nhập email.") @Email(message = "Email không đúng định dạng.")
    @Size(max = 100, message = "Email tối đa 100 ký tự.")
    private String email;
    @NotBlank(message = "Vui lòng nhập số điện thoại.")
    @Pattern(regexp = "[+0-9() .-]{7,20}", message = "Số điện thoại không hợp lệ.")
    private String phone;
    @NotNull(message = "Vui lòng chọn ngày sinh.") @Past(message = "Ngày sinh phải nằm trong quá khứ.")
    private LocalDate birthday;
    @NotBlank(message = "Vui lòng chọn giới tính.")
    @Pattern(regexp = "male|female|other", message = "Giá trị giới tính không hợp lệ.")
    private String gender;
    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự.")
    private String address;
    @NotBlank(message = "Vui lòng tạo tên đăng nhập.")
    @Size(min = 4, max = 100, message = "Tên đăng nhập cần từ 4 đến 100 ký tự.")
    @Pattern(regexp = "[A-Za-z0-9._-]+", message = "Tên đăng nhập chỉ dùng chữ, số, dấu chấm, gạch ngang.")
    private String username;
    @NotBlank(message = "Vui lòng tạo mật khẩu.")
    @Size(min = 10, max = 72, message = "Mật khẩu cần từ 10 đến 72 ký tự.")
    private String password;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
