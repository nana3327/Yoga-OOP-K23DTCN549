package com.yoga.service.impl;

import com.yoga.dao.ClassReviewDao;
import com.yoga.dao.ClassSessionDao;
import com.yoga.dao.TeacherDao;
import com.yoga.dao.UserDao;
import com.yoga.dto.TeacherDashboard;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import com.yoga.exception.BusinessRuleException;
import com.yoga.exception.ResourceNotFoundException;
import com.yoga.service.ClassService;
import com.yoga.service.TeacherPayrollService;
import com.yoga.service.TeacherPortalService;
import com.yoga.service.TeacherWorkLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tổng hợp lớp, lịch, review và giờ dạy của một giảng viên đã xác thực. */
@Service
public class TeacherPortalServiceImpl implements TeacherPortalService {
    private final UserDao userDao;
    private final TeacherDao teacherDao;
    private final ClassService classService;
    private final ClassSessionDao sessionDao;
    private final ClassReviewDao reviewDao;
    private final TeacherWorkLogService workLogService;
    private final TeacherPayrollService payrollService;

    public TeacherPortalServiceImpl(UserDao userDao, TeacherDao teacherDao, ClassService classService,
                                    ClassSessionDao sessionDao, ClassReviewDao reviewDao,
                                    TeacherWorkLogService workLogService, TeacherPayrollService payrollService) {
        this.userDao = userDao;
        this.teacherDao = teacherDao;
        this.classService = classService;
        this.sessionDao = sessionDao;
        this.reviewDao = reviewDao;
        this.workLogService = workLogService;
        this.payrollService = payrollService;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('TEACHER')")
    public TeacherDashboard dashboard(String username) {
        User user = userDao.findActiveByIdentifier(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản giảng viên."));
        if (user.getRole() != Role.TEACHER || user.getTeacherId() == null) {
            throw new BusinessRuleException("Tài khoản không gắn hồ sơ giảng viên.");
        }
        var teacher = teacherDao.findActiveById(user.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Hồ sơ giảng viên đã ngừng hoạt động."));
        return new TeacherDashboard(teacher, classService.listForTeacher(teacher.getId()),
                sessionDao.findSessions(null, teacher.getId()), reviewDao.findForTeacher(teacher.getId()),
                sessionDao.completedMinutes(teacher.getId()), workLogService.forTeacher(username),
                payrollService.forTeacher(username));
    }
}
