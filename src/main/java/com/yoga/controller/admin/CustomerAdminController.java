package com.yoga.controller.admin;

import com.yoga.dto.CustomerForm;
import com.yoga.entity.Customer;
import com.yoga.exception.BusinessRuleException;
import com.yoga.service.CustomerService;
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

/** Quản trị hồ sơ học viên và khóa tài khoản khi lưu trữ hồ sơ. */
@Controller
@RequestMapping("/admin/customers")
public class CustomerAdminController {
    private final CustomerService customerService;

    /**
     * Khởi tạo CustomerAdminController với các phụ thuộc hoặc dữ liệu ban đầu được cung cấp.
     * @param customerService giá trị customerService phục vụ thao tác
     */
    public CustomerAdminController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Truy vấn dữ liệu CustomerAdminController theo điều kiện đầu vào và các quy tắc lọc hiện hành.
     * @param keyword từ khóa tìm kiếm, có thể rỗng
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword, Model model) {
        model.addAttribute("customers", customerService.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý học viên");
        return "admin/customers/list";
    }

    /**
     * Nạp dữ liệu hiện có vào biểu mẫu để hiển thị màn hình cập nhật.
     * @param id mã định danh của đối tượng
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        Customer customer = customerService.findById(id);
        CustomerForm form = new CustomerForm();
        form.setFullName(customer.getFullName());
        form.setEmail(customer.getEmail());
        form.setPhone(customer.getPhone());
        form.setBirthday(customer.getBirthday());
        form.setGender(customer.getGender());
        form.setAddress(customer.getAddress());
        model.addAttribute("customerForm", form);
        model.addAttribute("customerId", id);
        return "admin/customers/form";
    }

    /**
     * Cập nhật dữ liệu CustomerAdminController và các liên kết nghiệp vụ tương ứng.
     * @param id mã định danh của đối tượng
     * @param customerForm giá trị customerForm phục vụ thao tác
     * @param errors kết quả validation của biểu mẫu
     * @param model mô hình dữ liệu chuyển sang Thymeleaf view
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}")
    public String update(@PathVariable long id, @Valid CustomerForm customerForm,
                         BindingResult errors, Model model, RedirectAttributes redirectAttributes) {
        if (errors.hasErrors()) {
            model.addAttribute("customerId", id);
            return "admin/customers/form";
        }
        try {
            customerService.update(id, customerForm);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật hồ sơ học viên.");
        } catch (BusinessRuleException exception) {
            errors.reject("customer.update", exception.getMessage());
            model.addAttribute("customerId", id);
            return "admin/customers/form";
        }
        return "redirect:/admin/customers";
    }

    /**
     * Loại bỏ dữ liệu CustomerAdminController theo chính sách xóa được tầng nghiệp vụ quy định.
     * @param id mã định danh của đối tượng
     * @param redirectAttributes thuộc tính flash dùng sau khi chuyển hướng
     * @return tên Thymeleaf view cần render hoặc URL redirect sau khi xử lý
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Đã lưu trữ hồ sơ học viên và khóa tài khoản.");
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/customers";
    }
}
