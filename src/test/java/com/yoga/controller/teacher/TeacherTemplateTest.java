package com.yoga.controller.teacher;

import com.yoga.config.SecurityConfig;
import com.yoga.dao.UserDao;
import com.yoga.dto.TeacherDashboard;
import com.yoga.entity.ClassSession;
import com.yoga.entity.Teacher;
import com.yoga.entity.TeacherWorkLog;
import com.yoga.enums.SessionStatus;
import com.yoga.enums.TeacherStatus;
import com.yoga.enums.WorkLogStatus;
import com.yoga.service.TeacherPortalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Kiểm tra các template giảng viên render được với dữ liệu nghiệp vụ thực tế. */
@WebMvcTest({TeacherDashboardController.class, TeacherFinanceController.class})
@Import(SecurityConfig.class)
@WithMockUser(username = "teacher1", roles = "TEACHER")
class TeacherTemplateTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeacherPortalService teacherPortalService;

    @MockitoBean
    private UserDao userDao;

    /** Chuẩn bị dashboard có buổi hoàn thành và bản ghi công để mọi biểu thức template được đánh giá. */
    @BeforeEach
    void prepareDashboard() {
        LocalDateTime startsAt = LocalDateTime.of(2026, 12, 1, 7, 0);
        Teacher teacher = new Teacher(1L, "Nguyễn Mai Anh", "mai.anh@vita.test", "0901000001",
                LocalDate.of(1988, 3, 12), 12, "Hatha Yoga", "Giảng viên demo", TeacherStatus.ACTIVE);
        ClassSession session = new ClassSession(1L, 1L, 1L, startsAt, startsAt.plusHours(1),
                SessionStatus.COMPLETED);
        TeacherWorkLog workLog = new TeacherWorkLog(1L, 1L, 1L, startsAt, startsAt.plusHours(1),
                60, new BigDecimal("300000"), new BigDecimal("300000"), WorkLogStatus.PAID, null);
        TeacherDashboard dashboard = new TeacherDashboard(teacher, List.of(), List.of(session), List.of(),
                60, List.of(workLog), List.of());
        when(teacherPortalService.dashboard("teacher1")).thenReturn(dashboard);
    }

    /** Dashboard giảng viên phải render thành HTTP 200. */
    @Test
    void dashboardRenders() throws Exception {
        mockMvc.perform(get("/teacher/dashboard")).andExpect(status().isOk());
    }

    /** Màn hình chấm công phải render thành HTTP 200. */
    @Test
    void workLogsRender() throws Exception {
        mockMvc.perform(get("/teacher/work-logs")).andExpect(status().isOk());
    }

    /** Màn hình bảng lương phải render thành HTTP 200. */
    @Test
    void payrollsRender() throws Exception {
        mockMvc.perform(get("/teacher/payrolls")).andExpect(status().isOk());
    }
}
