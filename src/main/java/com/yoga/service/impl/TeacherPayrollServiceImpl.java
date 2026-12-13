package com.yoga.service.impl;

import com.yoga.dao.TeacherDao;
import com.yoga.dao.TeacherPayrollDao;
import com.yoga.dao.TeacherWorkLogDao;
import com.yoga.dao.UserDao;
import com.yoga.dao.WorkLogTotals;
import com.yoga.entity.TeacherPayroll;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.TeacherPayrollService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Tạo kỳ lương chỉ từ work log đã duyệt, khóa dữ liệu để tránh trả trùng. */
@Service
public class TeacherPayrollServiceImpl implements TeacherPayrollService {
    private final TeacherPayrollDao payrollDao;
    private final TeacherWorkLogDao workLogDao;
    private final TeacherDao teacherDao;
    private final UserDao userDao;

    public TeacherPayrollServiceImpl(TeacherPayrollDao payrollDao, TeacherWorkLogDao workLogDao,
                                     TeacherDao teacherDao, UserDao userDao) {
        this.payrollDao = payrollDao;
        this.workLogDao = workLogDao;
        this.teacherDao = teacherDao;
        this.userDao = userDao;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<TeacherPayroll> allForAdmin() {
        return payrollDao.findAll(null);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('TEACHER')")
    public List<TeacherPayroll> forTeacher(String username) {
        User teacher = userDao.findActiveByIdentifier(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản giảng viên."));
        if (teacher.getRole() != Role.TEACHER || teacher.getTeacherId() == null) {
            throw new BusinessRuleException("Tài khoản không liên kết hồ sơ giảng viên.");
        }
        return payrollDao.findAll(teacher.getTeacherId());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public long generate(long teacherId, LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            throw new BusinessRuleException("Khoảng thời gian tính lương không hợp lệ.");
        }
        if (teacherDao.findActiveById(teacherId).isEmpty()) {
            throw new ResourceNotFoundException("Không tìm thấy giảng viên.");
        }
        List<Long> logIds = workLogDao.lockApprovedLogs(teacherId, start, end);
        if (logIds.isEmpty()) {
            throw new BusinessRuleException("Không có công đã duyệt chưa tính lương trong kỳ này.");
        }
        WorkLogTotals totals = workLogDao.summarizeLogs(logIds);
        long payrollId = payrollDao.insert(teacherId, start, end, totals.approvedMinutes(), totals.amount());
        workLogDao.attachToPayroll(logIds, payrollId);
        return payrollId;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void markPaid(long payrollId) {
        TeacherPayroll payroll = payrollDao.findById(payrollId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bảng lương."));
        if (!"APPROVED".equals(payroll.getStatus())) {
            throw new BusinessRuleException("Chỉ bảng lương đã duyệt mới được ghi nhận thanh toán.");
        }
        payrollDao.markPaid(payrollId);
        workLogDao.markPayrollLogsPaid(payrollId);
    }
}
