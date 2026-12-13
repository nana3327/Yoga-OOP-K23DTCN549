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

    /**
     * Khởi tạo TeacherWorkLogServiceImpl với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param workLogDao giá trị workLogDao phục vụ thao tác
     * @param sessionDao giá trị sessionDao phục vụ thao tác
     * @param userDao giá trị userDao phục vụ thao tác
     * @param defaultHourlyRate đơn giá giờ dạy mặc định từ cấu hình
     */
    public TeacherWorkLogServiceImpl(TeacherWorkLogDao workLogDao, ClassSessionDao sessionDao,
                                     UserDao userDao,
                                     @Value("${yoga.payroll.default-hourly-rate:250000}") BigDecimal defaultHourlyRate) {
        this.workLogDao = workLogDao;
        this.sessionDao = sessionDao;
        this.userDao = userDao;
        this.defaultHourlyRate = defaultHourlyRate;
    }

    /**
     * Lấy dữ liệu thuộc đúng hồ sơ giảng viên liên kết với tài khoản đăng nhập.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('TEACHER')")
    public List<TeacherWorkLog> forTeacher(String username) {
        return workLogDao.findForTeacher(requireTeacher(username).getTeacherId());
    }

    /**
     * Lấy các bản ghi công đang chờ quản trị viên xét duyệt.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<TeacherWorkLog> pendingForAdmin() {
        return workLogDao.findPending();
    }

    /**
     * Tiếp nhận đề nghị chấm công, kiểm tra buổi thuộc phân công và thời gian thực tế hợp lệ.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @param sessionId mã buổi học
     * @param actualStart thời điểm bắt đầu giảng dạy thực tế
     * @param actualEnd thời điểm kết thúc giảng dạy thực tế
     * @param note ghi chú nghiệp vụ, có thể để trống
     */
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

    /**
     * Duyệt bản ghi công đang chờ, tính số phút và số tiền theo đơn giá tại thời điểm chấm công.
     * @param adminUsername tên đăng nhập quản trị viên duyệt
     * @param workLogId mã bản ghi chấm công
     */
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

    /**
     * Từ chối bản ghi công đang chờ và đưa giá trị công, tiền về không.
     * @param workLogId mã bản ghi chấm công
     */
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

    /**
     * Xác thực tài khoản đang hoạt động có vai trò giảng viên và có hồ sơ liên kết.
     * @param username tên đăng nhập dùng để xác định người thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private User requireTeacher(String username) {
        User user = userDao.findActiveByIdentifier(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản giảng viên."));
        if (user.getRole() != Role.TEACHER || user.getTeacherId() == null) {
            throw new BusinessRuleException("Tài khoản không có quyền chấm công.");
        }
        return user;
    }
}
