package com.yoga.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Form cập nhật hồ sơ học viên phía quản trị. */
public class CustomerForm {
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
    @Pattern(regexp = "male|female|other", message = "Giá trị không hợp lệ.")
    private String gender;
    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự.")
    private String address;

    /**
     * Trả về thuộc tính FullName của đối tượng.
     * @return giá trị getFullName hiện tại
     */
    public String getFullName() { return fullName; }
    /**
     * Cập nhật thuộc tính FullName sau khi dữ liệu được binding.
     * @param fullName giá trị fullName cần sử dụng
     */
    public void setFullName(String fullName) { this.fullName = fullName; }
    /**
     * Trả về thuộc tính Email của đối tượng.
     * @return giá trị getEmail hiện tại
     */
    public String getEmail() { return email; }
    /**
     * Cập nhật thuộc tính Email sau khi dữ liệu được binding.
     * @param email giá trị email cần sử dụng
     */
    public void setEmail(String email) { this.email = email; }
    /**
     * Trả về thuộc tính Phone của đối tượng.
     * @return giá trị getPhone hiện tại
     */
    public String getPhone() { return phone; }
    /**
     * Cập nhật thuộc tính Phone sau khi dữ liệu được binding.
     * @param phone giá trị phone cần sử dụng
     */
    public void setPhone(String phone) { this.phone = phone; }
    /**
     * Trả về thuộc tính Birthday của đối tượng.
     * @return giá trị getBirthday hiện tại
     */
    public LocalDate getBirthday() { return birthday; }
    /**
     * Cập nhật thuộc tính Birthday sau khi dữ liệu được binding.
     * @param birthday giá trị birthday cần sử dụng
     */
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    /**
     * Trả về thuộc tính Gender của đối tượng.
     * @return giá trị getGender hiện tại
     */
    public String getGender() { return gender; }
    /**
     * Cập nhật thuộc tính Gender sau khi dữ liệu được binding.
     * @param gender giá trị gender cần sử dụng
     */
    public void setGender(String gender) { this.gender = gender; }
    /**
     * Trả về thuộc tính Address của đối tượng.
     * @return giá trị getAddress hiện tại
     */
    public String getAddress() { return address; }
    /**
     * Cập nhật thuộc tính Address sau khi dữ liệu được binding.
     * @param address giá trị address cần sử dụng
     */
    public void setAddress(String address) { this.address = address; }
}
