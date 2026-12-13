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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử nghiệp vụ chấm công CN05 với các DAO được mô phỏng bằng Mockito.
 * Các tình huống tập trung vào quyền sở hữu buổi học, trạng thái hoàn thành và giới hạn thời gian.
 */
@ExtendWith(MockitoExtension.class)
class TeacherWorkLogServiceImplTest {
    @Mock private TeacherWorkLogDao workLogDao;
    @Mock private ClassSessionDao sessionDao;
    @Mock private UserDao userDao;

    private TeacherWorkLogServiceImpl service;

    /**
     * Cập nhật thuộc tính Up của đối tượng TeacherWorkLogServiceImplTest.
     */
    @BeforeEach
    void setUp() {
        service = new TeacherWorkLogServiceImpl(workLogDao, sessionDao, userDao,
                new BigDecimal("300000"));
    }

    /**
     * Thực hiện thao tác teacherCannotSubmitWorkForAnotherTeachersSession trong phạm vi trách nhiệm của TeacherWorkLogServiceImplTest.
     */
    @Test
    void teacherCannotSubmitWorkForAnotherTeachersSession() {
        when(userDao.findActiveByIdentifier("teacher"))
                .thenReturn(Optional.of(user(10L, Role.TEACHER, 1L)));
        when(sessionDao.findById(7L)).thenReturn(Optional.of(new ClassSession(7L, 3L, 2L,
                LocalDateTime.of(2026, 12, 10, 7, 0),
                LocalDateTime.of(2026, 12, 10, 8, 0), SessionStatus.COMPLETED)));

        assertThrows(BusinessRuleException.class, () -> service.submit("teacher", 7L,
                LocalDateTime.of(2026, 12, 10, 7, 0),
                LocalDateTime.of(2026, 12, 10, 8, 0), null));
        verify(workLogDao, never()).insertPending(eq(2L), eq(7L), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), eq(null));
    }

    /**
     * Thực hiện thao tác approvalCalculatesPayFromApprovedMinutesAndSnapshotRate trong phạm vi trách nhiệm của TeacherWorkLogServiceImplTest.
     */
    @Test
    void approvalCalculatesPayFromApprovedMinutesAndSnapshotRate() {
        when(userDao.findActiveByIdentifier("admin"))
                .thenReturn(Optional.of(user(99L, Role.ADMIN, null)));
        when(workLogDao.findById(4L)).thenReturn(Optional.of(new TeacherWorkLog(4L, 2L, 8L,
                LocalDateTime.of(2026, 12, 10, 7, 0),
                LocalDateTime.of(2026, 12, 10, 8, 30), 0,
                new BigDecimal("300000"), BigDecimal.ZERO, WorkLogStatus.PENDING, null)));

        service.approve("admin", 4L);

        verify(workLogDao).updateApproval(4L, WorkLogStatus.APPROVED, 90,
                new BigDecimal("450000.00"), 99L);
    }

    /**
     * Thực hiện thao tác user trong phạm vi trách nhiệm của TeacherWorkLogServiceImplTest.
     * @param id mã định danh của đối tượng
     * @param role giá trị role phục vụ thao tác
     * @param teacherId mã giảng viên
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    private static User user(Long id, Role role, Long teacherId) {
        return new User(id, role == Role.ADMIN ? "admin" : "teacher",
                "demo@vita.test", "not-used-by-this-unit-test", role, null, teacherId, true);
    }
}
