package com.yoga.entity;

import com.yoga.enums.TeacherStatus;

import java.time.LocalDate;

/**
 * Hồ sơ chuyên môn giảng viên, kế thừa thông tin liên hệ từ Person.
 */
public final class Teacher extends Person {
    private final int experienceYears;
    private final String specialty;
    private final String description;
    private final TeacherStatus status;

    /**
     * Tạo một hồ sơ giảng viên.
     *
     * @param id mã giảng viên
     * @param fullName họ tên
     * @param email email duy nhất
     * @param phone số điện thoại duy nhất
     * @param birthday ngày sinh
     * @param experienceYears số năm kinh nghiệm
     * @param specialty chuyên môn
     * @param description giới thiệu
     * @param status trạng thái công tác
     */
    public Teacher(Long id, String fullName, String email, String phone, LocalDate birthday,
                   int experienceYears, String specialty, String description, TeacherStatus status) {
        super(id, fullName, email, phone, birthday);
        this.experienceYears = experienceYears;
        this.specialty = specialty;
        this.description = description;
        this.status = status;
    }

    /** @return số năm kinh nghiệm */
    public int getExperienceYears() { return experienceYears; }

    /** @return chuyên môn Yoga */
    public String getSpecialty() { return specialty; }

    /** @return nội dung giới thiệu */
    public String getDescription() { return description; }

    /** @return trạng thái công tác */
    public TeacherStatus getStatus() { return status; }
}
