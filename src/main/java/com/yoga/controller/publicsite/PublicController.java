package com.yoga.controller.publicsite;

import com.yoga.service.TeacherService;
import com.yoga.service.ClassService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Trang công khai không yêu cầu đăng nhập. */
@Controller
public class PublicController {
    private final TeacherService teacherService;
    private final ClassService classService;

    /**
     * Khởi tạo PublicController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param teacherService giá trị teacherService phục vụ thao tác
     * @param classService giá trị classService phục vụ thao tác
     */
    public PublicController(TeacherService teacherService, ClassService classService) {
        this.teacherService = teacherService;
        this.classService = classService;
    }

    /**
     * Thực hiện thao tác home trong phạm vi trách nhiệm của PublicController.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("teachers", teacherService.findPublicProfiles());
        model.addAttribute("classes", classService.listPublic());
        return "public/home";
    }

    /**
     * Thực hiện thao tác about trong phạm vi trách nhiệm của PublicController.
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/about")
    public String about() {
        return "public/about";
    }

    /**
     * Thực hiện thao tác teachers trong phạm vi trách nhiệm của PublicController.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/teachers")
    public String teachers(Model model) {
        model.addAttribute("teachers", teacherService.findPublicProfiles());
        return "public/teachers";
    }
}
