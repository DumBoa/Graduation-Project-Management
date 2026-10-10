package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.TaiKhoanDto;
import com.hyx.quanlydoan.service.TaiKhoanService;
import com.hyx.quanlydoan.util.PaginationUtil;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/tai-khoan")
public class AdminTaiKhoanController {

    private final TaiKhoanService taiKhoanService;

    public AdminTaiKhoanController(TaiKhoanService taiKhoanService) {
        this.taiKhoanService = taiKhoanService;
    }

    @GetMapping
    public String index(@RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "vaiTro", required = false) String vaiTro,
                        @RequestParam(value = "trangThai", required = false) Boolean trangThai,
                        @RequestParam(value = "page", defaultValue = "1") Integer page,
                        Model model) {
        List<TaiKhoanDto> allList = taiKhoanService.getAllTaiKhoan(keyword, vaiTro, trangThai);
        List<TaiKhoanDto> pagedList = PaginationUtil.paginate(allList, page, 5, model);

        model.addAttribute("taiKhoanList", pagedList);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedVaiTro", vaiTro != null ? vaiTro : "");
        model.addAttribute("selectedTrangThai", trangThai);

        if (!model.containsAttribute("newTaiKhoan")) {
            model.addAttribute("newTaiKhoan", new TaiKhoanDto());
        }

        return "admin/tai-khoan";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newTaiKhoan") TaiKhoanDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newTaiKhoan", result);
            redirectAttributes.addFlashAttribute("newTaiKhoan", dto);
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/tai-khoan";
        }

        try {
            taiKhoanService.taoTaiKhoan(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm tài khoản thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("newTaiKhoan", dto);
        }

        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("editTaiKhoan") TaiKhoanDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/tai-khoan";
        }

        try {
            taiKhoanService.capNhatTaiKhoan(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật tài khoản thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/toggle/{id}")
    public String toggleTrangThai(@PathVariable("id") Integer id,
                                  RedirectAttributes redirectAttributes) {
        try {
            taiKhoanService.toggleTrangThai(id);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật trạng thái khóa/mở khóa thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/reset-password/{id}")
    public String resetPassword(@PathVariable("id") Integer id,
                                @RequestParam("matKhauMoi") String matKhauMoi,
                                RedirectAttributes redirectAttributes) {
        try {
            taiKhoanService.resetMatKhau(id, matKhauMoi);
            redirectAttributes.addFlashAttribute("successMessage", "Đặt lại mật khẩu thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id,
                         RedirectAttributes redirectAttributes) {
        try {
            taiKhoanService.xoaTaiKhoan(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa tài khoản thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/tai-khoan";
    }
}
