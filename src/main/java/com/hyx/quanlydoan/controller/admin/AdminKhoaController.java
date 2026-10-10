package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.KhoaBoMonDto;
import com.hyx.quanlydoan.service.KhoaBoMonService;
import com.hyx.quanlydoan.util.PaginationUtil;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/khoa")
public class AdminKhoaController {

    private final KhoaBoMonService khoaBoMonService;

    public AdminKhoaController(KhoaBoMonService khoaBoMonService) {
        this.khoaBoMonService = khoaBoMonService;
    }

    @GetMapping
    public String index(@RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "page", defaultValue = "1") Integer page,
                        Model model) {
        List<KhoaBoMonDto> allList = khoaBoMonService.searchKhoa(keyword);
        List<KhoaBoMonDto> pagedList = PaginationUtil.paginate(allList, page, 5, model);

        model.addAttribute("khoaList", pagedList);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        if (!model.containsAttribute("newKhoa")) {
            model.addAttribute("newKhoa", new KhoaBoMonDto());
        }
        return "admin/khoa";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newKhoa") KhoaBoMonDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newKhoa", result);
            redirectAttributes.addFlashAttribute("newKhoa", dto);
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/khoa";
        }

        try {
            khoaBoMonService.createKhoa(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm Khoa / Bộ môn mới thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("newKhoa", dto);
        }

        return "redirect:/admin/khoa";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("editKhoa") KhoaBoMonDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/khoa";
        }

        try {
            khoaBoMonService.updateKhoa(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin Khoa / Bộ môn thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/khoa";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            khoaBoMonService.deleteKhoa(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa Khoa / Bộ môn thành công!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa Khoa / Bộ môn: " + e.getMessage());
        }
        return "redirect:/admin/khoa";
    }
}
