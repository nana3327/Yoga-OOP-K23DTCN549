package com.yoga.controller.admin;

import com.yoga.dao.TeacherDao;
import com.yoga.dto.ClassForm;
import com.yoga.dto.WeekdayOption;
import com.yoga.entity.Teacher;
import com.yoga.exception.BusinessRuleException;
import com.yoga.service.ClassService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** Quản trị lớp học, gán giảng viên và khởi tạo các buổi học theo lịch. */
@Controller
@RequestMapping("/admin/classes")
public class ClassAdminController {
    private final ClassService classService;
    private final TeacherDao teacherDao;

    /**
     * Khởi tạo ClassAdminController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param classService giá trị classService phục vụ thao tác
     * @param teacherDao giá trị teacherDao phục vụ thao tác
     */
    public ClassAdminController(ClassService classService, TeacherDao teacherDao) {
        this.classService = classService;
        this.teacherDao = teacherDao;
    }

    /**
     * Truy vấn dữ liệu ClassAdminController theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("classes", classService.listAdmin());
        model.addAttribute("pageTitle", "Lớp học & lịch dạy");
        return "admin/classes/list";
    }

    /**
     * Khởi tạo biểu mẫu rỗng và các thuộc tính cần thiết cho màn hình tạo mới.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("classForm", new ClassForm());
        model.addAttribute("teachers", activeTeachers());
        model.addAttribute("weekdayOptions", WeekdayOption.all());
        model.addAttribute("pageTitle", "Tạo lớp học");
        return "admin/classes/form";
    }

    /**
     * Tạo mới dữ liệu ClassAdminController sau khi kiểm tra các điều kiện đầu vào.
     * @param classForm giá trị classForm phục vụ thao tác
     * @param errors kết quả validation của biểu mẫu
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping
    public String create(@Valid ClassForm classForm, BindingResult errors, Model model,
                         RedirectAttributes redirectAttributes) {
        if (errors.hasErrors()) {
            model.addAttribute("teachers", activeTeachers());
            model.addAttribute("weekdayOptions", WeekdayOption.all());
            model.addAttribute("pageTitle", "Tạo lớp học");
            return "admin/classes/form";
        }
        try {
            classService.create(classForm);
        } catch (BusinessRuleException exception) {
            errors.reject("class.create", exception.getMessage());
            model.addAttribute("teachers", activeTeachers());
            model.addAttribute("weekdayOptions", WeekdayOption.all());
            model.addAttribute("pageTitle", "Tạo lớp học");
            return "admin/classes/form";
        }
        redirectAttributes.addFlashAttribute("success", "Đã tạo lớp và sinh các buổi học theo lịch.");
        return "redirect:/admin/classes";
    }

    /**
     * Nạp dữ liệu hiện có vào biểu mẫu để hiển thị màn hình cập nhật.
     * @param id mã định danh của đối tượng
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        var yogaClass = classService.findById(id);
        ClassForm form = new ClassForm();
        form.setId(yogaClass.getId());
        form.setTeacherId(yogaClass.getTeacherId());
        form.setName(yogaClass.getName());
        form.setWeekdays(yogaClass.getWeekdays().stream().sorted().toList());
        form.setStartTime(yogaClass.getStartTime());
        form.setEndTime(yogaClass.getEndTime());
        form.setStartDate(yogaClass.getStartDate());
        form.setEndDate(yogaClass.getEndDate());
        form.setCapacity(yogaClass.getCapacity());
        form.setMonthlyPrice(yogaClass.getMonthlyPrice());
        form.setLocation(yogaClass.getLocation());
        form.setDescription(yogaClass.getDescription());
        model.addAttribute("classForm", form);
        model.addAttribute("teachers", activeTeachers());
        model.addAttribute("weekdayOptions", WeekdayOption.all());
        model.addAttribute("pageTitle", "Cập nhật lớp học");
        return "admin/classes/form";
    }

    /**
     * Cập nhật dữ liệu ClassAdminController và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param classForm giá trị classForm phục vụ thao tác
     * @param errors kết quả validation của biểu mẫu
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}")
    public String update(@PathVariable long id, @Valid ClassForm classForm, BindingResult errors,
                         Model model, RedirectAttributes redirectAttributes) {
        if (errors.hasErrors()) {
            model.addAttribute("teachers", activeTeachers());
            model.addAttribute("pageTitle", "Cập nhật lớp học");
            return "admin/classes/form";
        }
        try {
            classService.update(id, classForm);
        } catch (BusinessRuleException exception) {
            errors.reject("class.update", exception.getMessage());
            model.addAttribute("teachers", activeTeachers());
            model.addAttribute("pageTitle", "Cập nhật lớp học");
            return "admin/classes/form";
        }
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin lớp.");
        return "redirect:/admin/classes";
    }

    /**
     * Loại bỏ dữ liệu ClassAdminController theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            classService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Đã lưu trữ lớp học.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/classes";
    }

    /**
     * Thực hiện thao tác activeTeachers trong phạm vi trách nhiệm của ClassAdminController.
     * @return tập dữ liệu phù hợp với điều kiện truy vấn; không trả về null
     */
    private List<Teacher> activeTeachers() {
        return teacherDao.findPublicProfiles();
    }
}
