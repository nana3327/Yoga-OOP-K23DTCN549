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

    public TeacherServiceImpl(TeacherDao teacherDao, UserDao userDao, PasswordEncoder passwordEncoder) {
        this.teacherDao = teacherDao;
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Teacher> search(String keyword) {
        return teacherDao.search(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Teacher> findPublicProfiles() {
        return teacherDao.findPublicProfiles();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Teacher findById(long teacherId) {
        return teacherDao.findActiveById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giảng viên."));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Map<Long, Integer> assignedClassCounts(List<Teacher> teachers) {
        return teacherDao.assignedClassCounts(teachers.stream().map(Teacher::getId).toList());
    }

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

    private void validateUnique(String email, String phone, Long exceptId) {
        if (teacherDao.existsEmail(email.trim(), exceptId)) {
            throw new BusinessRuleException("Email giảng viên đã tồn tại.");
        }
        if (teacherDao.existsPhone(phone.trim(), exceptId)) {
            throw new BusinessRuleException("Số điện thoại giảng viên đã tồn tại.");
        }
    }

    private static Teacher toEntity(Long id, TeacherForm form) {
        return new Teacher(id, form.getFullName().trim(), form.getEmail().trim(), form.getPhone().trim(),
                form.getBirthday(), form.getExperienceYears(), form.getSpecialty().trim(),
                form.getDescription().trim(), form.getStatus());
    }
}
