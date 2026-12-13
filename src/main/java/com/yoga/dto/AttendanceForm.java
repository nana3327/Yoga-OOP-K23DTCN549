package com.yoga.dto;

import com.yoga.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Form điểm danh một học viên trong một buổi học cụ thể. */
public class AttendanceForm {
    @NotNull(message = "Không tìm thấy mã đăng ký.")
    private Long registrationId;
    @NotNull(message = "Vui lòng chọn trạng thái điểm danh.")
    private AttendanceStatus status;
    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.")
    private String note;

    /**
     * Trả về thuộc tính RegistrationId của đối tượng.
     * @return giá trị getRegistrationId hiện tại
     */
    public Long getRegistrationId() { return registrationId; }
    /**
     * Cập nhật thuộc tính RegistrationId sau khi dữ liệu được binding.
     * @param registrationId giá trị registrationId cần sử dụng
     */
    public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    /**
     * Trả về thuộc tính Status của đối tượng.
     * @return giá trị getStatus hiện tại
     */
    public AttendanceStatus getStatus() { return status; }
    /**
     * Cập nhật thuộc tính Status sau khi dữ liệu được binding.
     * @param status giá trị status cần sử dụng
     */
    public void setStatus(AttendanceStatus status) { this.status = status; }
    /**
     * Trả về thuộc tính Note của đối tượng.
     * @return giá trị getNote hiện tại
     */
    public String getNote() { return note; }
    /**
     * Cập nhật thuộc tính Note sau khi dữ liệu được binding.
     * @param note giá trị note cần sử dụng
     */
    public void setNote(String note) { this.note = note; }
}
