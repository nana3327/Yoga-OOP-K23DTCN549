package com.yoga.entity;

import com.yoga.enums.RegistrationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Đăng ký của một học viên tham gia một lớp Yoga.
 */
public final class Registration {
    private final Long id;
    private final Long customerId;
    private final Long classId;
    private final int packageMonths;
    private final BigDecimal discountPercent;
    private final BigDecimal finalPrice;
    private final RegistrationStatus status;
    private final LocalDateTime createdAt;

    /**
     * Khởi tạo đơn đăng ký với trạng thái và số tiền đã được tính tại Service.
     *
     * @param id mã đơn
     * @param customerId mã học viên
     * @param classId mã lớp
     * @param packageMonths số tháng đăng ký
     * @param discountPercent phần trăm giảm
     * @param finalPrice tổng tiền sau giảm
     * @param status trạng thái đơn
     * @param createdAt thời điểm tạo
     */
    public Registration(Long id, Long customerId, Long classId, int packageMonths,
                        BigDecimal discountPercent, BigDecimal finalPrice,
                        RegistrationStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.classId = classId;
        this.packageMonths = packageMonths;
        this.discountPercent = discountPercent;
        this.finalPrice = finalPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    /** @return mã đơn */
    public Long getId() { return id; }
    /** @return mã học viên */
    public Long getCustomerId() { return customerId; }
    /** @return mã lớp */
    public Long getClassId() { return classId; }
    /** @return thời hạn gói */
    public int getPackageMonths() { return packageMonths; }
    /** @return phần trăm giảm */
    public BigDecimal getDiscountPercent() { return discountPercent; }
    /** @return tổng tiền sau giảm */
    public BigDecimal getFinalPrice() { return finalPrice; }
    /** @return trạng thái */
    public RegistrationStatus getStatus() { return status; }
    /** @return thời điểm tạo */
    public LocalDateTime getCreatedAt() { return createdAt; }
}
