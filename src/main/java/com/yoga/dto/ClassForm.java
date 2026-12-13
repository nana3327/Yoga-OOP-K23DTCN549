package com.yoga.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Form lớp học, gồm lịch lặp trong tuần và ngày hiệu lực. */
public class ClassForm {
    private Long id;
    @NotNull(message = "Vui lòng chọn giảng viên.") private Long teacherId;
    @NotBlank(message = "Vui lòng nhập tên lớp.") @Size(max = 100, message = "Tên lớp tối đa 100 ký tự.")
    private String name;
    @NotEmpty(message = "Chọn ít nhất một ngày học.") private List<Integer> weekdays = new ArrayList<>();
    @NotNull(message = "Chọn giờ bắt đầu.") private LocalTime startTime;
    @NotNull(message = "Chọn giờ kết thúc.") private LocalTime endTime;
    @NotNull(message = "Chọn ngày khai giảng.") private LocalDate startDate;
    @NotNull(message = "Chọn ngày kết thúc.") private LocalDate endDate;
    @Min(value = 1, message = "Sức chứa tối thiểu là 1.") @Max(value = 500, message = "Sức chứa tối đa là 500.")
    private int capacity = 12;
    @NotNull(message = "Nhập học phí tháng.") @DecimalMin(value = "0.00", message = "Học phí không thể âm.")
    private BigDecimal monthlyPrice = BigDecimal.ZERO;
    @NotBlank(message = "Nhập phòng học.") @Size(max = 100, message = "Tên địa điểm tối đa 100 ký tự.")
    private String location;
    @Size(max = 500, message = "Mô tả tối đa 500 ký tự.") private String description = "";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Integer> getWeekdays() { return weekdays; }
    public void setWeekdays(List<Integer> weekdays) { this.weekdays = weekdays; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public void setMonthlyPrice(BigDecimal monthlyPrice) { this.monthlyPrice = monthlyPrice; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
