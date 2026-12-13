package com.yoga.controller.admin;

import com.yoga.dto.TeacherCreateForm;
import com.yoga.dto.TeacherForm;
import com.yoga.entity.Teacher;
import com.yoga.exception.BusinessRuleException;
import com.yoga.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** Giao diện quản trị CRUD giảng viên, bảo vệ bởi Spring Security và Service. */
@Controller
@RequestMapping("/admin/teachers")
public class TeacherAdminController {
    private final TeacherService teacherService;

    public TeacherAdminController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword, Model model) {
        List<Teacher> teachers = teacherService.search(keyword);
        model.addAttribute("teachers", teachers);
        model.addAttribute("classCounts", teacherService.assignedClassCounts(teachers));
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý giảng viên");
        return "admin/teachers/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("teacherForm", new TeacherCreateForm());
        model.addAttribute("pageTitle", "Thêm giảng viên");
        return "admin/teachers/form";
    }

    @PostMapping
    public String create(@Valid TeacherCreateForm teacherForm, BindingResult bindingResult,
                         Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Thêm giảng viên");
            return "admin/teachers/form";
        }
        try {
            teacherService.create(teacherForm);
        } catch (BusinessRuleException exception) {
            bindingResult.reject("teacher.create", exception.getMessage());
            model.addAttribute("pageTitle", "Thêm giảng viên");
            return "admin/teachers/form";
        }
        redirectAttributes.addFlashAttribute("success", "Đã tạo hồ sơ và tài khoản giảng viên.");
        return "redirect:/admin/teachers";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        Teacher teacher = teacherService.findById(id);
        model.addAttribute("teacherForm", toForm(teacher));
        model.addAttribute("pageTitle", "Cập nhật giảng viên");
        return "admin/teachers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id, @Valid TeacherForm teacherForm,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Cập nhật giảng viên");
            return "admin/teachers/form";
        }
        try {
            teacherService.update(id, teacherForm);
        } catch (BusinessRuleException exception) {
            bindingResult.reject("teacher.update", exception.getMessage());
            model.addAttribute("pageTitle", "Cập nhật giảng viên");
            return "admin/teachers/form";
        }
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin giảng viên.");
        return "redirect:/admin/teachers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Đã lưu trữ hồ sơ giảng viên.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/teachers";
    }

    private static TeacherForm toForm(Teacher teacher) {
        TeacherForm form = new TeacherForm();
        form.setId(teacher.getId());
        form.setFullName(teacher.getFullName());
        form.setEmail(teacher.getEmail());
        form.setPhone(teacher.getPhone());
        form.setBirthday(teacher.getBirthday());
        form.setExperienceYears(teacher.getExperienceYears());
        form.setSpecialty(teacher.getSpecialty());
        form.setDescription(teacher.getDescription());
        form.setStatus(teacher.getStatus());
        return form;
    }
}
