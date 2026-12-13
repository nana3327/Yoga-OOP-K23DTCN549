package com.yoga.entity;

import java.time.LocalDate;

/**
 * Lớp trừu tượng chứa dữ liệu nhận diện chung của người dùng nghiệp vụ.
 */
public abstract class Person {
    private final Long id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final LocalDate birthday;

    /**
     * Khởi tạo phần thông tin chung cho giảng viên hoặc học viên.
     *
     * @param id mã bản ghi, có thể null khi tạo mới
     * @param fullName họ tên
     * @param email email liên hệ
     * @param phone số điện thoại
     * @param birthday ngày sinh
     */
    protected Person(Long id, String fullName, String email, String phone, LocalDate birthday) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.birthday = birthday;
    }

    /** @return mã định danh của người */
    public Long getId() { return id; }

    /** @return họ tên */
    public String getFullName() { return fullName; }

    /** @return email */
    public String getEmail() { return email; }

    /** @return số điện thoại */
    public String getPhone() { return phone; }

    /** @return ngày sinh */
    public LocalDate getBirthday() { return birthday; }
}
