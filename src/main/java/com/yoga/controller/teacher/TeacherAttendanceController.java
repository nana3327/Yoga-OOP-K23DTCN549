package com.yoga.controller.teacher;

import com.yoga.dto.AttendanceForm;
import com.yoga.exception.BusinessRuleException;
import com.yoga.service.AttendanceService;
import com.yoga.service.TeacherPortalService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Điểm danh roster của buổi học do giảng viên đăng nhập phụ trách. */
@Controller
@RequestMapping("/teacher/sessions")
public class TeacherAttendanceController {
    private final AttendanceService attendanceService;
    private final TeacherPortalService teacherPortalService;

    public TeacherAttendanceController(AttendanceService attendanceService, TeacherPortalService teacherPortalService) {
        this.attendanceService = attendanceService;
        this.teacherPortalService = teacherPortalService;
    }

    @GetMapping("/{sessionId}/attendance")
    public String roster(@PathVariable long sessionId, Authentication authentication, Model model) {
        model.addAttribute("rows", attendanceService.rosterForTeacher(authentication.getName(), sessionId));
        model.addAttribute("sessionId", sessionId);
        model.addAttribute("teacherName", teacherPortalService.dashboard(authentication.getName()).teacher().getFullName());
        return "teacher/attendance";
    }

    @PostMapping("/{sessionId}/attendance")
    public String mark(@PathVariable long sessionId, @Valid AttendanceForm attendanceForm,
                       BindingResult errors, Authentication authentication, Model model,
                       RedirectAttributes redirectAttributes) {
        if (errors.hasErrors()) {
            model.addAttribute("rows", attendanceService.rosterForTeacher(authentication.getName(), sessionId));
            model.addAttribute("sessionId", sessionId);
            return "teacher/attendance";
        }
        try {
            attendanceService.markForTeacher(authentication.getName(), sessionId,
                    attendanceForm.getRegistrationId(), attendanceForm.getStatus(), attendanceForm.getNote());
            redirectAttributes.addFlashAttribute("success", "Đã lưu điểm danh học viên.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/teacher/sessions/" + sessionId + "/attendance";
    }

    @PostMapping("/{sessionId}/complete")
    public String complete(@PathVariable long sessionId, Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            attendanceService.completeSession(authentication.getName(), sessionId);
            redirectAttributes.addFlashAttribute("success", "Đã hoàn thành buổi học.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/teacher/dashboard";
    }
}
