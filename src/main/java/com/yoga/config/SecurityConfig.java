package com.yoga.config;

import com.yoga.dao.UserDao;
import com.yoga.entity.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/** Cấu hình xác thực BCrypt, phân quyền URL và xử lý CSRF cho form web. */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    /**
     * Thực hiện thao tác passwordEncoder trong phạm vi trách nhiệm của SecurityConfig.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Thực hiện thao tác userDetailsService trong phạm vi trách nhiệm của SecurityConfig.
     * @param userDao giá trị userDao phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Bean
    public UserDetailsService userDetailsService(UserDao userDao) {
        return identifier -> {
            User account = userDao.findActiveByIdentifier(identifier)
                    .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản."));
            return org.springframework.security.core.userdetails.User
                    .withUsername(account.getUsername())
                    .password(account.getPasswordHash())
                    .roles(account.getRole().name())
                    .disabled(!account.isActive())
                    .build();
        };
    }

    /**
     * Thực hiện thao tác roleRedirectHandler trong phạm vi trách nhiệm của SecurityConfig.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @Bean
    public AuthenticationSuccessHandler roleRedirectHandler() {
        return (request, response, authentication) -> {
            if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                response.sendRedirect("/admin/dashboard");
            } else if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))) {
                response.sendRedirect("/teacher/dashboard");
            } else {
                response.sendRedirect("/customer/dashboard");
            }
        };
    }

    /**
     * Thực hiện thao tác securityFilterChain trong phạm vi trách nhiệm của SecurityConfig.
     * @param http giá trị http phục vụ thao tác
     * @param roleRedirectHandler giá trị roleRedirectHandler phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     * @throws Exception khi không thể hoàn thành thao tác theo hợp đồng của phương thức
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationSuccessHandler roleRedirectHandler) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/about", "/classes", "/classes/*", "/teachers", "/login",
                                "/register", "/css/**", "/js/**", "/images/**", "/error/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/teacher/**").hasRole("TEACHER")
                        .requestMatchers("/customer/**").hasRole("CUSTOMER")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("identifier")
                        .passwordParameter("password")
                        .successHandler(roleRedirectHandler)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                .exceptionHandling(errors -> errors.accessDeniedPage("/error/403"));
        return http.build();
    }

    /**
     * Thực hiện thao tác authenticationManager trong phạm vi trách nhiệm của SecurityConfig.
     * @param configuration giá trị configuration phục vụ thao tác
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     * @throws Exception khi không thể hoàn thành thao tác theo hợp đồng của phương thức
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
