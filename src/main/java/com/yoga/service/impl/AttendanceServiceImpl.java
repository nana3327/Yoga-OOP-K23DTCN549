package com.yoga.service.impl;

import com.yoga.dao.AttendanceDao;
import com.yoga.dao.ClassSessionDao;
import com.yoga.dao.RegistrationDao;
import com.yoga.dao.UserDao;
import com.yoga.dto.AttendanceRosterRow;
import com.yoga.dto.AttendanceHistory;
import com.yoga.entity.ClassSession;
import com.yoga.entity.Registration;
import com.yoga.entity.User;
import com.yoga.enums.RegistrationStatus;
import com.yoga.enums.Role;
import com.yoga.enums.SessionStatus;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.AttendanceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Nghiệp vụ chuyên cần gắn buổi học, đăng ký và tài khoản người thực hiện. */
@Service
public class AttendanceServiceImpl implements AttendanceService {
    private final AttendanceDao attendanceDao;
    private final ClassSessionDao sessionDao;
    private final RegistrationDao registrationDao;
    private final UserDao userDao;

    /**
     * Khởi tạo AttendanceServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param attendanceDao giá trị attendanceDao phục vụ thao tác
     * @param sessionDao giá trị sessionDao phục vụ thao tác
     * @param registrationDao giá trị registrationDao phục vụ thao tác
     * @param userDao giá trị userDao phục vụ thao tác
     */
    public AttendanceServiceImpl(AttendanceDao attendanceDao, ClassSessionDao sessionDao,
                                 RegistrationDao registrationDao, UserDao userDao) {
        this.attendanceDao = attendanceDao;
        this.sessionDao = sessionDao;
        this.registrationDao = registrationDao;
        this.userDao = userDao;
    }

    /**
     * Thực hiện thao tác rosterForTeacher trong phạm vi trách nhiệm của AttendanceServiceImpl.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('TEACHER')")
    public List<AttendanceRosterRow> rosterForTeacher(String username, long sessionId) {
        User teacher = requireTeacher(username);
        requireAssignedSession(teacher, sessionId);
        return attendanceDao.findRosterForSession(sessionId);
    }

    /**
     * Thực hiện thao tác markForTeacher trong phạm vi trách nhiệm của AttendanceServiceImpl.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     * @param registrationId mã đăng ký lớp
     * @param status trạng thái nghiệp vụ cần áp dụng
     * @param note ghi chú nghiệp vụ, có thể để trống
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('TEACHER')")
    public void markForTeacher(String username, long sessionId, long registrationId,
                               com.yoga.enums.AttendanceStatus status, String note) {
        User teacher = requireTeacher(username);
        ClassSession session = requireAssignedSession(teacher, sessionId);
        if (session.getStatus() == SessionStatus.CANCELLED || session.getStartsAt().isAfter(LocalDateTime.now().plusHours(2))) {
            throw new BusinessRuleException("Chưa thể điểm danh buổi học đã hủy hoặc chưa bắt đầu.");
        }
        Registration registration = registrationDao.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đăng ký học viên."));
        if (!registration.getClassId().equals(session.getClassId())
                || registration.getStatus() != RegistrationStatus.CONFIRMED) {
            throw new BusinessRuleException("Học viên không có đăng ký đã xác nhận cho buổi học này.");
        }
        if (status == null) throw new BusinessRuleException("Vui lòng chọn trạng thái điểm danh.");
        attendanceDao.upsert(registrationId, sessionId, status,
                note == null ? null : note.trim(), teacher.getId());
    }

    /**
     * Thực hiện thao tác completeSession trong phạm vi trách nhiệm của AttendanceServiceImpl.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     */
    @Override
    @Transactional
    @PreAuthorize("hasRole('TEACHER')")
    public void completeSession(String username, long sessionId) {
        User teacher = requireTeacher(username);
        ClassSession session = requireAssignedSession(teacher, sessionId);
        if (session.getStatus() == SessionStatus.CANCELLED || session.getEndsAt().isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("Chỉ có thể hoàn thành buổi đã kết thúc.");
        }
        sessionDao.updateStatus(sessionId, SessionStatus.COMPLETED);
    }

    /**
     * Thực hiện thao tác historyForCustomer trong phạm vi trách nhiệm của AttendanceServiceImpl.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<AttendanceHistory> historyForCustomer(String username) {
        User user = userDao.findActiveByIdentifier(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản học viên."));
        if (user.getRole() != Role.CUSTOMER || user.getCustomerId() == null) {
            throw new BusinessRuleException("Tài khoản không liên kết hồ sơ học viên.");
        }
        return attendanceDao.findHistoryForCustomer(user.getCustomerId());
    }

    /**
     * Xác thực tài khoản đang hoạt động có vai trò giảng viên và có hồ sơ liên kết.
     * @param identifier giá trị identifier phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private User requireTeacher(String identifier) {
        User user = userDao.findActiveByIdentifier(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));
        if (user.getRole() != Role.TEACHER || user.getTeacherId() == null) {
            throw new BusinessRuleException("Tài khoản không có quyền giảng dạy.");
        }
        return user;
    }

    /**
     * Thực hiện thao tác requireAssignedSession trong phạm vi trách nhiệm của AttendanceServiceImpl.
     * @param teacher đối tượng giảng viên nguồn
     * @param sessionId mã buổi học
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private ClassSession requireAssignedSession(User teacher, long sessionId) {
        ClassSession session = sessionDao.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi học."));
        if (!teacher.getTeacherId().equals(session.getTeacherId())) {
            throw new BusinessRuleException("Buổi học không thuộc phân công của bạn.");
        }
        return session;
    }
}
