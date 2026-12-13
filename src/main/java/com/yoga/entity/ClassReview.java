package com.yoga.entity;

import java.time.LocalDateTime;

/**
 * Đánh giá của học viên cho một lớp sau khi đã tham dự buổi học.
 */
public final class ClassReview {
    private final Long id;
    private final Long customerId;
    private final Long classId;
    private final int rating;
    private final String comment;
    private final LocalDateTime createdAt;

    /**
     * Khởi tạo đánh giá lớp.
     *
     * @param id mã đánh giá
     * @param customerId mã học viên
     * @param classId mã lớp
     * @param rating số sao từ 1 đến 5
     * @param comment nội dung
     * @param createdAt thời điểm gửi
     */
    public ClassReview(Long id, Long customerId, Long classId, int rating,
                       String comment, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.classId = classId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    /** @return mã review */
    public Long getId() { return id; }
    /** @return mã học viên */
    public Long getCustomerId() { return customerId; }
    /** @return mã lớp */
    public Long getClassId() { return classId; }
    /** @return số sao */
    public int getRating() { return rating; }
    /** @return bình luận */
    public String getComment() { return comment; }
    /** @return thời điểm tạo */
    public LocalDateTime getCreatedAt() { return createdAt; }
}
