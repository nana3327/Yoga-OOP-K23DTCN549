package com.yoga.exception;

/** Ngoại lệ nghiệp vụ an toàn để hiển thị dưới dạng thông báo cho người dùng. */
public class BusinessRuleException extends RuntimeException {
    /**
     * Khởi tạo BusinessRuleException với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param message giá trị message phục vụ thao tác
     */
    public BusinessRuleException(String message) {
        super(message);
    }
}
