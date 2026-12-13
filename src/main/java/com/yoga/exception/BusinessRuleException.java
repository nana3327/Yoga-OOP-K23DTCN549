package com.yoga.exception;

/** Ngoại lệ nghiệp vụ an toàn để hiển thị dưới dạng thông báo cho người dùng. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
