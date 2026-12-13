package com.yoga.exception;

/**
 * Bao bọc lỗi SQL để giữ nguyên nguyên nhân kỹ thuật qua tầng DAO.
 */
public class DataAccessException extends RuntimeException {
    /**
     * @param message mô tả thao tác database thất bại
     * @param cause lỗi JDBC gốc
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
