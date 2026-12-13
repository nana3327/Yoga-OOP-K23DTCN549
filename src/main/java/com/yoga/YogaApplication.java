package com.yoga;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi chạy ứng dụng quản lý trung tâm Yoga.
 */
@SpringBootApplication
public class YogaApplication {
    /**
     * Thực hiện thao tác main trong phạm vi trách nhiệm của YogaApplication.
     * @param args giá trị args phục vụ thao tác
     */
    public static void main(String[] args) {
        SpringApplication.run(YogaApplication.class, args);
    }
}
