package com.yoga.service;

import com.yoga.dto.TeacherCreateForm;
import com.yoga.dto.TeacherForm;
import com.yoga.entity.Teacher;

import java.util.List;
import java.util.Map;

/** Hợp đồng nghiệp vụ cho quản lý hồ sơ và tài khoản giảng viên. */
public interface TeacherService {
    /**
     * Truy vấn dữ liệu TeacherService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Teacher> search(String keyword);

    /**
     * Lấy các hồ sơ giảng viên được phép công khai trên trang giới thiệu.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<Teacher> findPublicProfiles();

    /**
     * Truy vấn dữ liệu TeacherService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    Teacher findById(long teacherId);

    /**
     * Đếm số lớp được phân công cho từng giảng viên để phục vụ màn hình quản trị.
     * @param teachers danh sách giảng viên cần tổng hợp
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Map<Long, Integer> assignedClassCounts(List<Teacher> teachers);

    /**
     * Tạo mới dữ liệu TeacherService sau khi kiểm tra các điều kiện đầu vào.
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long create(TeacherCreateForm form);

    /**
     * Cập nhật dữ liệu TeacherService và các liên kết nghiệp vụ tương ứng.
     * @param teacherId mã giảng viên
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     */
    void update(long teacherId, TeacherForm form);

    /**
     * Loại bỏ dữ liệu TeacherService theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param teacherId mã giảng viên
     */
    void delete(long teacherId);
}
