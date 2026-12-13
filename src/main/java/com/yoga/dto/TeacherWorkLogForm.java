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

    /**
     * Trả về thuộc tính SessionId của đối tượng.
     * @return giá trị getSessionId hiện tại
     */
    public Long getSessionId() { return sessionId; }
    /**
     * Cập nhật thuộc tính SessionId sau khi dữ liệu được binding.
     * @param sessionId giá trị sessionId cần sử dụng
     */
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    /**
     * Trả về thuộc tính ActualStart của đối tượng.
     * @return giá trị getActualStart hiện tại
     */
    public LocalDateTime getActualStart() { return actualStart; }
    /**
     * Cập nhật thuộc tính ActualStart sau khi dữ liệu được binding.
     * @param actualStart giá trị actualStart cần sử dụng
     */
    public void setActualStart(LocalDateTime actualStart) { this.actualStart = actualStart; }
    /**
     * Trả về thuộc tính ActualEnd của đối tượng.
     * @return giá trị getActualEnd hiện tại
     */
    public LocalDateTime getActualEnd() { return actualEnd; }
    /**
     * Cập nhật thuộc tính ActualEnd sau khi dữ liệu được binding.
     * @param actualEnd giá trị actualEnd cần sử dụng
     */
    public void setActualEnd(LocalDateTime actualEnd) { this.actualEnd = actualEnd; }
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
