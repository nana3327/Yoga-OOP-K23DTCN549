package com.yoga.dao;

import com.yoga.entity.Teacher;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Hợp đồng truy cập hồ sơ giảng viên. */
public interface TeacherDao {
    /**
     * Truy vấn dữ liệu TeacherDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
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
     * Truy vấn dữ liệu TeacherDao theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param id mã định danh của đối tượng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Optional<Teacher> findActiveById(long id);

    /**
     * Kiểm tra ràng buộc TeacherDao tương ứng với điều kiện được cung cấp.
     * @param email email cần kiểm tra hoặc lưu
     * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean existsEmail(String email, Long exceptId);

    /**
     * Kiểm tra ràng buộc TeacherDao tương ứng với điều kiện được cung cấp.
     * @param phone số điện thoại cần kiểm tra hoặc lưu
     * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean existsPhone(String phone, Long exceptId);

    /**
     * Kiểm tra ràng buộc TeacherDao tương ứng với điều kiện được cung cấp.
     * @param teacherId mã giảng viên
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean hasCurrentClasses(long teacherId);

    /**
     * Thực hiện thao tác lockActiveTeacher trong phạm vi trách nhiệm của TeacherDao.
     * @param teacherId mã giảng viên
     * @return true nếu điều kiện được thỏa mãn; ngược lại false
     */
    boolean lockActiveTeacher(long teacherId);

    /**
     * Tạo mới dữ liệu TeacherDao sau khi kiểm tra các điều kiện đầu vào.
     * @param teacher đối tượng giảng viên nguồn
     * @return mã định danh hoặc giá trị số đã tính được
     */
    long insert(Teacher teacher);

    /**
     * Cập nhật dữ liệu TeacherDao và các liên kết nghiệp vụ tương ứng.
     * @param teacher đối tượng giảng viên nguồn
     */
    void update(Teacher teacher);

    /**
     * Loại bỏ dữ liệu TeacherDao theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param teacherId mã giảng viên
     */
    void softDelete(long teacherId);

    /**
     * Đếm số lớp được phân công cho từng giảng viên để phục vụ màn hình quản trị.
     * @param teacherIds giá trị teacherIds phục vụ thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    Map<Long, Integer> assignedClassCounts(Collection<Long> teacherIds);
}
