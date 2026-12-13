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

    public Long getRegistrationId() { return registrationId; }
    public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
