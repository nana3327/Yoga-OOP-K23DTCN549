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
     * Trả về thuộc tính TeacherId của đối tượng.
     * @return giá trị getTeacherId hiện tại
     */
    public Long getTeacherId() { return teacherId; }
    /**
     * Cập nhật thuộc tính TeacherId sau khi dữ liệu được binding.
     * @param teacherId giá trị teacherId cần sử dụng
     */
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    /**
     * Trả về thuộc tính Name của đối tượng.
     * @return giá trị getName hiện tại
     */
    public String getName() { return name; }
    /**
     * Cập nhật thuộc tính Name sau khi dữ liệu được binding.
     * @param name giá trị name cần sử dụng
     */
    public void setName(String name) { this.name = name; }
    /**
     * Trả về thuộc tính Weekdays của đối tượng.
     * @return giá trị getWeekdays hiện tại
     */
    public List<Integer> getWeekdays() { return weekdays; }
    /**
     * Cập nhật thuộc tính Weekdays sau khi dữ liệu được binding.
     * @param weekdays giá trị weekdays cần sử dụng
     */
    public void setWeekdays(List<Integer> weekdays) { this.weekdays = weekdays; }
    /**
     * Trả về thuộc tính StartTime của đối tượng.
     * @return giá trị getStartTime hiện tại
     */
    public LocalTime getStartTime() { return startTime; }
    /**
     * Cập nhật thuộc tính StartTime sau khi dữ liệu được binding.
     * @param startTime giá trị startTime cần sử dụng
     */
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    /**
     * Trả về thuộc tính EndTime của đối tượng.
     * @return giá trị getEndTime hiện tại
     */
    public LocalTime getEndTime() { return endTime; }
    /**
     * Cập nhật thuộc tính EndTime sau khi dữ liệu được binding.
     * @param endTime giá trị endTime cần sử dụng
     */
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    /**
     * Trả về thuộc tính StartDate của đối tượng.
     * @return giá trị getStartDate hiện tại
     */
    public LocalDate getStartDate() { return startDate; }
    /**
     * Cập nhật thuộc tính StartDate sau khi dữ liệu được binding.
     * @param startDate giá trị startDate cần sử dụng
     */
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    /**
     * Trả về thuộc tính EndDate của đối tượng.
     * @return giá trị getEndDate hiện tại
     */
    public LocalDate getEndDate() { return endDate; }
    /**
     * Cập nhật thuộc tính EndDate sau khi dữ liệu được binding.
     * @param endDate giá trị endDate cần sử dụng
     */
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    /**
     * Trả về thuộc tính Capacity của đối tượng.
     * @return giá trị getCapacity hiện tại
     */
    public int getCapacity() { return capacity; }
    /**
     * Cập nhật thuộc tính Capacity sau khi dữ liệu được binding.
     * @param capacity giá trị capacity cần sử dụng
     */
    public void setCapacity(int capacity) { this.capacity = capacity; }
    /**
     * Trả về thuộc tính MonthlyPrice của đối tượng.
     * @return giá trị getMonthlyPrice hiện tại
     */
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    /**
     * Cập nhật thuộc tính MonthlyPrice sau khi dữ liệu được binding.
     * @param monthlyPrice giá trị monthlyPrice cần sử dụng
     */
    public void setMonthlyPrice(BigDecimal monthlyPrice) { this.monthlyPrice = monthlyPrice; }
    /**
     * Trả về thuộc tính Location của đối tượng.
     * @return giá trị getLocation hiện tại
     */
    public String getLocation() { return location; }
    /**
     * Cập nhật thuộc tính Location sau khi dữ liệu được binding.
     * @param location giá trị location cần sử dụng
     */
    public void setLocation(String location) { this.location = location; }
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
}
