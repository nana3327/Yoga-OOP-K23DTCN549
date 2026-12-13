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

    public PublicController(TeacherService teacherService, ClassService classService) {
        this.teacherService = teacherService;
        this.classService = classService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("teachers", teacherService.findPublicProfiles());
        model.addAttribute("classes", classService.listPublic());
        return "public/home";
    }

    @GetMapping("/about")
    public String about() {
        return "public/about";
    }

    @GetMapping("/teachers")
    public String teachers(Model model) {
        model.addAttribute("teachers", teacherService.findPublicProfiles());
        return "public/teachers";
    }
}
