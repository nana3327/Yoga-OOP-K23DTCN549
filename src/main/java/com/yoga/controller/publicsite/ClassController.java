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

    /**
     * Khởi tạo ClassController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param classService giá trị classService phục vụ thao tác
     * @param reviewService giá trị reviewService phục vụ thao tác
     */
    public ClassController(ClassService classService, ClassReviewService reviewService) {
        this.classService = classService;
        this.reviewService = reviewService;
    }

    /**
     * Truy vấn dữ liệu ClassController theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("classes", classService.listPublic());
        return "public/classes";
    }

    /**
     * Thực hiện thao tác detail trong phạm vi trách nhiệm của ClassController.
     * @param id mã định danh của đối tượng
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return kết quả của thao tác theo kiểu dữ liệu khai báo
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("yogaClass", classService.findById(id));
        model.addAttribute("reviews", reviewService.forClass(id));
        return "public/class-detail";
    }
}
