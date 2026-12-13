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

    /**
     * Trả về thuộc tính Id của đối tượng.
     * @return giá trị getId hiện tại
     */
    public Long getId() { return id; }
    /**
     * Cập nhật thuộc tính Id sau khi dữ liệu được binding.
     * @param id giá trị id cần sử dụng
     */
    public void setId(Long id) { this.id = id; }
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
     * Trả về thuộc tính ExperienceYears của đối tượng.
     * @return giá trị getExperienceYears hiện tại
     */
    public int getExperienceYears() { return experienceYears; }
    /**
     * Cập nhật thuộc tính ExperienceYears sau khi dữ liệu được binding.
     * @param experienceYears giá trị experienceYears cần sử dụng
     */
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }
    /**
     * Trả về thuộc tính Specialty của đối tượng.
     * @return giá trị getSpecialty hiện tại
     */
    public String getSpecialty() { return specialty; }
    /**
     * Cập nhật thuộc tính Specialty sau khi dữ liệu được binding.
     * @param specialty giá trị specialty cần sử dụng
     */
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    /**
     * Trả về thuộc tính Description của đối tượng.
     * @return giá trị getDescription hiện tại
     */
    public String getDescription() { return description; }
    /**
     * Cập nhật thuộc tính Description sau khi dữ liệu được binding.
     * @param description giá trị description cần sử dụng
     */
    public void setDescription(String description) { this.description = description; }
    /**
     * Trả về thuộc tính Status của đối tượng.
     * @return giá trị getStatus hiện tại
     */
    public TeacherStatus getStatus() { return status; }
    /**
     * Cập nhật thuộc tính Status sau khi dữ liệu được binding.
     * @param status giá trị status cần sử dụng
     */
    public void setStatus(TeacherStatus status) { this.status = status; }
}
