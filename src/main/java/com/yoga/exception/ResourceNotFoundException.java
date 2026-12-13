package com.yoga.exception;

/** Báo cáo bản ghi không tồn tại hoặc không thể truy cập. */
public class ResourceNotFoundException extends RuntimeException {
    /**
     * Khởi tạo ResourceNotFoundException với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param message giá trị message phục vụ thao tác
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
