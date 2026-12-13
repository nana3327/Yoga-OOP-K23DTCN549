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

    /**
     * Khởi tạo TeacherAdminController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param teacherService giá trị teacherService phục vụ thao tác
     */
    public TeacherAdminController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    /**
     * Truy vấn dữ liệu TeacherAdminController theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword, Model model) {
        List<Teacher> teachers = teacherService.search(keyword);
        model.addAttribute("teachers", teachers);
        model.addAttribute("classCounts", teacherService.assignedClassCounts(teachers));
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý giảng viên");
        return "admin/teachers/list";
    }

    /**
     * Khởi tạo biểu mẫu rỗng và các thuộc tính cần thiết cho màn hình tạo mới.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("teacherForm", new TeacherCreateForm());
        model.addAttribute("pageTitle", "Thêm giảng viên");
        return "admin/teachers/form";
    }

    /**
     * Tạo mới dữ liệu TeacherAdminController sau khi kiểm tra các điều kiện đầu vào.
     * @param teacherForm biểu mẫu thông tin giảng viên cần xử lý
     * @param bindingResult kết quả binding và validation của biểu mẫu
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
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

    /**
     * Nạp dữ liệu hiện có vào biểu mẫu để hiển thị màn hình cập nhật.
     * @param id mã định danh của đối tượng
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        Teacher teacher = teacherService.findById(id);
        model.addAttribute("teacherForm", toForm(teacher));
        model.addAttribute("pageTitle", "Cập nhật giảng viên");
        return "admin/teachers/form";
    }

    /**
     * Cập nhật dữ liệu TeacherAdminController và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param teacherForm biểu mẫu thông tin giảng viên cần xử lý
     * @param bindingResult kết quả binding và validation của biểu mẫu
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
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

    /**
     * Loại bỏ dữ liệu TeacherAdminController theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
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

    /**
     * Sao chép dữ liệu đối tượng nghiệp vụ sang biểu mẫu dùng cho màn hình cập nhật.
     * @param teacher đối tượng giảng viên nguồn
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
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
