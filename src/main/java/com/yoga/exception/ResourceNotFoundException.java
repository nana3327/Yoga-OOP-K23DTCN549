package com.yoga.exception;

/** Báo cáo bản ghi không tồn tại hoặc không thể truy cập. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
