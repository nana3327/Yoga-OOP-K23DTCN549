package com.yoga.entity;

import com.yoga.enums.Role;

/**
 * Tài khoản đăng nhập và liên kết tùy chọn tới hồ sơ học viên/giảng viên.
 */
public final class User {
    private final Long id;
    private final String username;
    private final String email;
    private final String passwordHash;
    private final Role role;
    private final Long customerId;
    private final Long teacherId;
    private final boolean active;

    /**
     * Khởi tạo tài khoản; không nhận mật khẩu thô.
     *
     * @param id mã tài khoản
     * @param username tên đăng nhập
     * @param email email
     * @param passwordHash chuỗi băm mật khẩu
     * @param role vai trò
     * @param customerId mã hồ sơ học viên
     * @param teacherId mã hồ sơ giảng viên
     * @param active tài khoản còn hoạt động hay không
     */
    public User(Long id, String username, String email, String passwordHash, Role role,
                Long customerId, Long teacherId, boolean active) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.customerId = customerId;
        this.teacherId = teacherId;
        this.active = active;
    }

    /** @return mã tài khoản */
    public Long getId() { return id; }

    /** @return tên đăng nhập */
    public String getUsername() { return username; }

    /** @return email */
    public String getEmail() { return email; }

    /** @return chuỗi băm; không hiển thị trên giao diện */
    public String getPasswordHash() { return passwordHash; }

    /** @return vai trò */
    public Role getRole() { return role; }

    /** @return mã học viên liên kết, có thể null */
    public Long getCustomerId() { return customerId; }

    /** @return mã giảng viên liên kết, có thể null */
    public Long getTeacherId() { return teacherId; }

    /** @return true nếu tài khoản được phép đăng nhập */
    public boolean isActive() { return active; }
}
