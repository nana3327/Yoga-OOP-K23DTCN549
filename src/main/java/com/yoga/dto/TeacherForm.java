package com.yoga.dto;

import com.yoga.enums.TeacherStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Form binding giảng viên, được kiểm tra bởi Jakarta Validation trước khi vào Service. */
public class TeacherForm {
    private Long id;

    @NotBlank(message = "Vui lòng nhập họ tên.")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự.")
    private String fullName;

    @NotBlank(message = "Vui lòng nhập email.")
    @Email(message = "Email không đúng định dạng.")
    @Size(max = 100, message = "Email tối đa 100 ký tự.")
    private String email;

    @NotBlank(message = "Vui lòng nhập số điện thoại.")
    @Pattern(regexp = "[+0-9() .-]{7,20}", message = "Số điện thoại không hợp lệ.")
    private String phone;

    @NotNull(message = "Vui lòng chọn ngày sinh.")
    @Past(message = "Ngày sinh phải nằm trong quá khứ.")
    private LocalDate birthday;

    @Min(value = 0, message = "Số năm kinh nghiệm không thể âm.")
    @Max(value = 80, message = "Số năm kinh nghiệm không hợp lệ.")
    private int experienceYears;

    @NotBlank(message = "Vui lòng nhập chuyên môn.")
    @Size(max = 100, message = "Chuyên môn tối đa 100 ký tự.")
    private String specialty;

    @NotBlank(message = "Vui lòng nhập giới thiệu.")
    @Size(max = 500, message = "Giới thiệu tối đa 500 ký tự.")
    private String description;

    @NotNull(message = "Vui lòng chọn trạng thái.")
    private TeacherStatus status = TeacherStatus.ACTIVE;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }
    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TeacherStatus getStatus() { return status; }
    public void setStatus(TeacherStatus status) { this.status = status; }
}
