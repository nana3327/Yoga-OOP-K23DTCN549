package com.yoga.service.impl;

import com.yoga.dao.ClassSessionDao;
import com.yoga.dao.TeacherWorkLogDao;
import com.yoga.dao.UserDao;
import com.yoga.entity.ClassSession;
import com.yoga.entity.TeacherWorkLog;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import com.yoga.enums.SessionStatus;
import com.yoga.enums.WorkLogStatus;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.TeacherWorkLogService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Tách chấm công giảng viên khỏi điểm danh học viên, xác nhận công do admin duyệt. */
@Service
public class TeacherWorkLogServiceImpl implements TeacherWorkLogService {
    private final TeacherWorkLogDao workLogDao;
    private final ClassSessionDao sessionDao;
    private final UserDao userDao;
    private final BigDecimal defaultHourlyRate;

    public TeacherWorkLogServiceImpl(TeacherWorkLogDao workLogDao, ClassSessionDao sessionDao,
                                     UserDao userDao,
                                     @Value("${yoga.payroll.default-hourly-rate:250000}") BigDecimal defaultHourlyRate) {
        this.workLogDao = workLogDao;
        this.sessionDao = sessionDao;
        this.userDao = userDao;
        this.defaultHourlyRate = defaultHourlyRate;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('TEACHER')")
    public List<TeacherWorkLog> forTeacher(String username) {
        return workLogDao.findForTeacher(requireTeacher(username).getTeacherId());
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<TeacherWorkLog> pendingForAdmin() {
        return workLogDao.findPending();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('TEACHER')")
    public void submit(String username, long sessionId, LocalDateTime actualStart,
                       LocalDateTime actualEnd, String note) {
        User teacher = requireTeacher(username);
        if (actualStart == null || actualEnd == null || !actualEnd.isAfter(actualStart)) {
            throw new BusinessRuleException("Khoảng thời gian chấm công không hợp lệ.");
        }
        ClassSession session = sessionDao.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi học."));
        if (!teacher.getTeacherId().equals(session.getTeacherId())) {
            throw new BusinessRuleException("Buổi học không thuộc phân công của bạn.");
        }
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new BusinessRuleException("Chỉ buổi học đã hoàn thành mới được gửi chấm công.");
        }
        long minutes = Duration.between(actualStart, actualEnd).toMinutes();
        if (minutes < 15 || minutes > 300
                || actualStart.isBefore(session.getStartsAt().minusHours(2))
                || actualEnd.isAfter(session.getEndsAt().plusHours(2))) {
            throw new BusinessRuleException("Thời gian thực tế phải hợp lý và nằm trong khoảng 2 giờ quanh lịch buổi.");
        }
        workLogDao.insertPending(teacher.getTeacherId(), sessionId, actualStart, actualEnd,
                defaultHourlyRate, note == null ? null : note.trim());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void approve(String adminUsername, long workLogId) {
        User admin = userDao.findActiveByIdentifier(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản quản trị."));
        TeacherWorkLog log = workLogDao.findById(workLogId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản ghi công."));
        if (admin.getRole() != Role.ADMIN || log.getStatus() != WorkLogStatus.PENDING) {
            throw new BusinessRuleException("Bản ghi công không ở trạng thái chờ duyệt.");
        }
        int minutes = Math.toIntExact(Duration.between(log.getActualStart(), log.getActualEnd()).toMinutes());
        BigDecimal amount = log.getHourlyRateSnapshot().multiply(BigDecimal.valueOf(minutes))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        workLogDao.updateApproval(workLogId, WorkLogStatus.APPROVED, minutes, amount, admin.getId());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void reject(long workLogId) {
        TeacherWorkLog log = workLogDao.findById(workLogId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bản ghi công."));
        if (log.getStatus() != WorkLogStatus.PENDING) {
            throw new BusinessRuleException("Chỉ bản ghi đang chờ mới được từ chối.");
        }
        workLogDao.updateApproval(workLogId, WorkLogStatus.REJECTED, 0, BigDecimal.ZERO, null);
    }

    private User requireTeacher(String username) {
        User user = userDao.findActiveByIdentifier(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản giảng viên."));
        if (user.getRole() != Role.TEACHER || user.getTeacherId() == null) {
            throw new BusinessRuleException("Tài khoản không có quyền chấm công.");
        }
        return user;
    }
}
