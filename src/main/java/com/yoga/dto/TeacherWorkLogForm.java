package com.yoga.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** Form giảng viên đề nghị xác nhận công của một buổi đã hoàn thành. */
public class TeacherWorkLogForm {
    @NotNull(message = "Không tìm thấy buổi học.")
    private Long sessionId;
    @NotNull(message = "Nhập thời điểm bắt đầu thực tế.")
    private LocalDateTime actualStart;
    @NotNull(message = "Nhập thời điểm kết thúc thực tế.")
    private LocalDateTime actualEnd;
    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.")
    private String note;

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public LocalDateTime getActualStart() { return actualStart; }
    public void setActualStart(LocalDateTime actualStart) { this.actualStart = actualStart; }
    public LocalDateTime getActualEnd() { return actualEnd; }
    public void setActualEnd(LocalDateTime actualEnd) { this.actualEnd = actualEnd; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
