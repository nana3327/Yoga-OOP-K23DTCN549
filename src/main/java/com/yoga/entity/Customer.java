package com.yoga.entity;

import java.time.LocalDate;

/**
 * Hồ sơ học viên, dùng chung thông tin cá nhân với giảng viên.
 */
public final class Customer extends Person {
    private final String gender;
    private final String address;

    /**
     * Tạo hồ sơ học viên.
     *
     * @param id mã học viên
     * @param fullName họ tên
     * @param email email
     * @param phone số điện thoại
     * @param birthday ngày sinh
     * @param gender giới tính
     * @param address địa chỉ
     */
    public Customer(Long id, String fullName, String email, String phone, LocalDate birthday,
                    String gender, String address) {
        super(id, fullName, email, phone, birthday);
        this.gender = gender;
        this.address = address;
    }

    /** @return giới tính */
    public String getGender() { return gender; }

    /** @return địa chỉ */
    public String getAddress() { return address; }
}
