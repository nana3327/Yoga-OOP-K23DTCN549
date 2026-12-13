package com.yoga.dao;

import com.yoga.entity.YogaClass;

import java.util.List;
import java.util.Optional;

/** Hợp đồng truy xuất lớp học, sức chứa và lịch phân công. */
public interface YogaClassDao {
    /**
     * Truy vấn dữ liệu YogaClassDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @param includeFull giá trị includeFull phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    List<YogaClass> findAll(Long teacherId, boolean includeFull);

    /**
     * Truy vấn dữ liệu YogaClassDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<YogaClass> findById(long id);

    /**
     * Thực hiện thao tác lockById trong phạm vi trách nhiệm của YogaClassDao.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<YogaClass> lockById(long id);

    /**
     * Kiểm tra ràng buộc YogaClassDao tương ứng với điều kiện được cung cấp.
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean hasActiveRegistrations(long classId);

    /**
     * Kiểm tra ràng buộc YogaClassDao tương ứng với điều kiện được cung cấp.
     * @param classId giá trị classId phục vụ thao tác
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean hasSessions(long classId);

    /**
     * Tạo mới dữ liệu YogaClassDao sau khi kiểm tra các điều kiện đầu vào.
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long insert(YogaClass yogaClass);

    /**
     * Cập nhật dữ liệu YogaClassDao và các liên kết nghiệp vụ tương ứng.
     * @param yogaClass giá trị yogaClass phục vụ thao tác
     */
    void update(YogaClass yogaClass);

    /**
     * Loại bỏ dữ liệu YogaClassDao theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     */
    void softDelete(long id);
}
