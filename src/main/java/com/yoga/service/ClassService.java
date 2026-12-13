package com.yoga.service;

import com.yoga.dto.ClassForm;
import com.yoga.entity.YogaClass;

import java.util.List;

/** Hợp đồng nghiệp vụ lớp học, lịch phân công và buổi dạy. */
public interface ClassService {
    /**
     * Truy vấn dữ liệu ClassService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<YogaClass> listPublic();

    /**
     * Truy vấn dữ liệu ClassService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<YogaClass> listAdmin();

    /**
     * Truy vấn dữ liệu ClassService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<YogaClass> listForTeacher(long teacherId);

    /**
     * Truy vấn dữ liệu ClassService theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    YogaClass findById(long id);

    /**
     * Tạo mới dữ liệu ClassService sau khi kiểm tra các điều kiện đầu vào.
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long create(ClassForm form);

    /**
     * Cập nhật dữ liệu ClassService và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     */
    void update(long id, ClassForm form);

    /**
     * Loại bỏ dữ liệu ClassService theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    void delete(long id);
}
