package com.yoga.service.impl;

import com.yoga.dao.TeacherDao;
import com.yoga.dao.UserDao;
import com.yoga.dto.TeacherCreateForm;
import com.yoga.dto.TeacherForm;
import com.yoga.entity.Teacher;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.TeacherService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Triển khai nghiệp vụ giảng viên và cập nhật nguyên tử hồ sơ/tài khoản. */
@Service
public class TeacherServiceImpl implements TeacherService {
    private final TeacherDao teacherDao;
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    /**
     * Khởi tạo TeacherServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param teacherDao giá trị teacherDao phục vụ thao tác
     * @param userDao giá trị userDao phục vụ thao tác
     * @param passwordEncoder giá trị passwordEncoder phục vụ thao tác
     */
    public TeacherServiceImpl(TeacherDao teacherDao, UserDao userDao, PasswordEncoder passwordEncoder) {
        this.teacherDao = teacherDao;
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Truy vấn dữ liệu TeacherServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Teacher> search(String keyword) {
        return teacherDao.search(keyword);
    }

    /**
     * Lấy các hồ sơ giảng viên được phép công khai trên trang giới thiệu.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    public List<Teacher> findPublicProfiles() {
        return teacherDao.findPublicProfiles();
    }

    /**
     * Truy vấn dữ liệu TeacherServiceImpl theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param teacherId mã giảng viên
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Teacher findById(long teacherId) {
        return teacherDao.findActiveById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giảng viên."));
    }

    /**
     * Đếm số lớp được phân công cho từng giảng viên để phục vụ màn hình quản trị.
     * @param teachers danh sách giảng viên cần tổng hợp
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Map<Long, Integer> assignedClassCounts(List<Teacher> teachers) {
        return teacherDao.assignedClassCounts(teachers.stream().map(Teacher::getId).toList());
    }

    /**
     * Tạo mới dữ liệu TeacherServiceImpl sau khi kiểm tra các điều kiện đầu vào.
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return mã định danh hoặc giá trị số đã tính được
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public long create(TeacherCreateForm form) {
        validateUnique(form.getEmail(), form.getPhone(), null);
        long teacherId = teacherDao.insert(toEntity(null, form));
        userDao.insert(new User(null, form.getUsername().trim(), form.getEmail().trim(),
                passwordEncoder.encode(form.getInitialPassword()), Role.TEACHER, null, teacherId, true));
        form.setInitialPassword(null);
        return teacherId;
    }

    /**
     * Cập nhật dữ liệu TeacherServiceImpl và các liên kết nghiệp vụ tương ứng.
     * @param teacherId mã giảng viên
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void update(long teacherId, TeacherForm form) {
        if (teacherDao.findActiveById(teacherId).isEmpty()) {
            throw new ResourceNotFoundException("Không tìm thấy giảng viên hoặc hồ sơ đã xóa.");
        }
        validateUnique(form.getEmail(), form.getPhone(), teacherId);
        Teacher updated = toEntity(teacherId, form);
        teacherDao.update(updated);
        userDao.updateTeacherAccountEmail(teacherId, form.getEmail().trim());
    }

    /**
     * Loại bỏ dữ liệu TeacherServiceImpl theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param teacherId mã giảng viên
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long teacherId) {
        if (teacherDao.findActiveById(teacherId).isEmpty()) {
            throw new ResourceNotFoundException("Không tìm thấy giảng viên hoặc hồ sơ đã xóa.");
        }
        if (teacherDao.hasCurrentClasses(teacherId)) {
            throw new BusinessRuleException("Không thể xóa giảng viên còn phụ trách lớp đang diễn ra.");
        }
        teacherDao.softDelete(teacherId);
        userDao.setTeacherAccountActive(teacherId, false);
    }

    /**
     * Kiểm tra email và số điện thoại không trùng với hồ sơ giảng viên đang tồn tại.
     * @param email email cần kiểm tra hoặc lưu
     * @param phone số điện thoại cần kiểm tra hoặc lưu
     * @param exceptId mã hồ sơ được loại trừ khi kiểm tra trùng
     */
    private void validateUnique(String email, String phone, Long exceptId) {
        if (teacherDao.existsEmail(email.trim(), exceptId)) {
            throw new BusinessRuleException("Email giảng viên đã tồn tại.");
        }
        if (teacherDao.existsPhone(phone.trim(), exceptId)) {
            throw new BusinessRuleException("Số điện thoại giảng viên đã tồn tại.");
        }
    }

    /**
     * Chuyển dữ liệu biểu mẫu đã chuẩn hóa thành đối tượng nghiệp vụ để lưu trữ.
     * @param id mã định danh của đối tượng
     * @param form biểu mẫu chứa dữ liệu đầu vào đã binding
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private static Teacher toEntity(Long id, TeacherForm form) {
        return new Teacher(id, form.getFullName().trim(), form.getEmail().trim(), form.getPhone().trim(),
                form.getBirthday(), form.getExperienceYears(), form.getSpecialty().trim(),
                form.getDescription().trim(), form.getStatus());
    }
}
