package com.yoga.config;

import com.yoga.controller.auth.AuthController;
import com.yoga.dao.UserDao;
import com.yoga.entity.User;
import com.yoga.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Kiểm tra form login, CSRF và chuyển hướng theo ba vai trò của hệ thống. */
@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class LoginSecurityTest {
    private static final String DEMO_HASH =
            "$2a$12$p0JuoayI.og0Dc7OytY9/.CyDMyKH5Wy8FZifFg9QXFZov/5vjf3K";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserDao userDao;

    /** Chuẩn bị ba tài khoản demo mà không truy cập database thật. */
    @BeforeEach
    void configureDemoAccounts() {
        when(userDao.findActiveByIdentifier(anyString())).thenAnswer(invocation -> {
            String identifier = invocation.getArgument(0);
            return switch (identifier) {
                case "admin" -> Optional.of(user(1L, "admin", Role.ADMIN, null, null));
                case "teacher1" -> Optional.of(user(2L, "teacher1", Role.TEACHER, null, 1L));
                case "member01" -> Optional.of(user(7L, "member01", Role.CUSTOMER, 1L, null));
                default -> Optional.empty();
            };
        });
    }

    /** GET /login phải render form POST có các field và CSRF token. */
    @Test
    void loginPageContainsExpectedFormAndCsrfToken() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("action=\"/login\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("method=\"post\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"identifier\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"password\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"_csrf\"")));
    }

    /** ADMIN đăng nhập đúng phải được chuyển tới dashboard quản trị. */
    @Test
    void adminLoginRedirectsToAdminDashboard() throws Exception {
        assertLoginRedirect("admin", "/admin/dashboard");
    }

    /** TEACHER đăng nhập đúng phải được chuyển tới dashboard giảng viên. */
    @Test
    void teacherLoginRedirectsToTeacherDashboard() throws Exception {
        assertLoginRedirect("teacher1", "/teacher/dashboard");
    }

    /** CUSTOMER đăng nhập đúng phải được chuyển tới dashboard học viên. */
    @Test
    void customerLoginRedirectsToCustomerDashboard() throws Exception {
        assertLoginRedirect("member01", "/customer/dashboard");
    }

    /**
     * Gửi POST qua Spring Security với CSRF hợp lệ và kiểm tra URL đích.
     *
     * @param identifier username của tài khoản demo
     * @param expectedUrl URL dashboard tương ứng với vai trò
     */
    private void assertLoginRedirect(String identifier, String expectedUrl) throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("identifier", identifier)
                        .param("password", "Vita@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(expectedUrl));
    }

    /** Tạo entity tài khoản dùng riêng cho kiểm thử Security filter. */
    private static User user(long id, String username, Role role, Long customerId, Long teacherId) {
        return new User(id, username, username + "@vita.test", DEMO_HASH,
                role, customerId, teacherId, true);
    }
}
