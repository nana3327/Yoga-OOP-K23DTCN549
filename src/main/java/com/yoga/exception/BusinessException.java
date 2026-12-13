package com.yoga.exception;

/**
 * Ngoại lệ thể hiện một quy tắc nghiệp vụ không được thỏa mãn.
 */
public class BusinessException extends Exception {
    /**
     * @param message thông báo có thể hiển thị an toàn cho người dùng
     */
    public BusinessException(String message) {
        super(message);
    }
}
