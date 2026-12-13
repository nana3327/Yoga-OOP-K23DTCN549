package com.yoga.controller.publicsite;

import com.yoga.service.ClassService;
import com.yoga.service.ClassReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/** Danh sách lớp công khai và trang thông tin chi tiết. */
@Controller
@RequestMapping("/classes")
public class ClassController {
    private final ClassService classService;
    private final ClassReviewService reviewService;

    public ClassController(ClassService classService, ClassReviewService reviewService) {
        this.classService = classService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("classes", classService.listPublic());
        return "public/classes";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("yogaClass", classService.findById(id));
        model.addAttribute("reviews", reviewService.forClass(id));
        return "public/class-detail";
    }
}
