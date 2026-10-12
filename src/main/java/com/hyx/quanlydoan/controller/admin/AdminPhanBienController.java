package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.GiangVienDto;
import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.dto.PhanBienDto;
import com.hyx.quanlydoan.service.GiangVienService;
import com.hyx.quanlydoan.service.PhanBienService;
import com.hyx.quanlydoan.util.PaginationUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/phan-bien")
public class AdminPhanBienController {

    private final PhanBienService phanBienService;
    private final GiangVienService giangVienService;

    public AdminPhanBienController(PhanBienService phanBienService, GiangVienService giangVienService) {
        this.phanBienService = phanBienService;
        this.giangVienService = giangVienService;
    }

    @GetMapping
    public String index(@RequestParam(value = "page", defaultValue = "1") Integer page, Model model) {
        List<PhanBienDto> phanBienList = phanBienService.getAllPhanBien();
        List<HoSoDto> hoSoChoPhanBien = phanBienService.getHoSoChoPhanBien();
        List<GiangVienDto> giangVienList = giangVienService.getAllGiangVien();

        // Phân trang 5 phản biện / trang
        List<PhanBienDto> pagedList = PaginationUtil.paginate(phanBienList, page, 5, model);

        model.addAttribute("phanBienList", pagedList);
        model.addAttribute("hoSoChoPhanBien", hoSoChoPhanBien);
        model.addAttribute("giangVienList", giangVienList);

        return "admin/phan-bien";
    }

    @PostMapping("/phan-cong")
    public String phanCong(@RequestParam("hoSoId") Integer hoSoId,
                           @RequestParam("giangVienId") Integer giangVienId,
                           RedirectAttributes redirectAttributes) {
        try {
            phanBienService.phanCongPhanBien(hoSoId, giangVienId);
            redirectAttributes.addFlashAttribute("successMessage", "Phân công cán bộ phản biện thành công!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể phân công: " + e.getMessage());
        }
        return "redirect:/admin/phan-bien";
    }

    @PostMapping("/xoa/{id}")
    public String xoaPhanCong(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            phanBienService.xoaPhanCong(id);
            redirectAttributes.addFlashAttribute("successMessage", "Hủy phân công phản biện thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/phan-bien";
    }
}
