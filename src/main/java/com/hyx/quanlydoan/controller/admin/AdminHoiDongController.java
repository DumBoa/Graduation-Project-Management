package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.GiangVienDto;
import com.hyx.quanlydoan.dto.HoiDongDto;
import com.hyx.quanlydoan.service.GiangVienService;
import com.hyx.quanlydoan.service.HoiDongService;
import com.hyx.quanlydoan.util.PaginationUtil;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/hoi-dong")
public class AdminHoiDongController {

    private final HoiDongService hoiDongService;
    private final GiangVienService giangVienService;

    public AdminHoiDongController(HoiDongService hoiDongService, GiangVienService giangVienService) {
        this.hoiDongService = hoiDongService;
        this.giangVienService = giangVienService;
    }

    @GetMapping
    public String index(Model model,
                        @RequestParam(value = "page", defaultValue = "1") Integer page) {
        List<HoiDongDto> allList = hoiDongService.getAllHoiDong();
        List<GiangVienDto> giangVienList = giangVienService.getAllGiangVien();

        List<HoiDongDto> pagedList = PaginationUtil.paginate(allList, page, 4, model);

        model.addAttribute("hoiDongList", pagedList);
        model.addAttribute("giangVienList", giangVienList);

        if (!model.containsAttribute("newHoiDong")) {
            model.addAttribute("newHoiDong", new HoiDongDto());
        }
        return "admin/hoi-dong";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newHoiDong") HoiDongDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/hoi-dong";
        }

        try {
            hoiDongService.createHoiDong(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thành lập hội đồng '" + dto.getTenHoiDong() + "' thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể tạo hội đồng: " + e.getMessage());
        }

        return "redirect:/admin/hoi-dong";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("editHoiDong") HoiDongDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/hoi-dong";
        }

        try {
            hoiDongService.updateHoiDong(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hội đồng thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }

        return "redirect:/admin/hoi-dong";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            hoiDongService.deleteHoiDong(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa hội đồng thành công!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa hội đồng: " + e.getMessage());
        }
        return "redirect:/admin/hoi-dong";
    }

    @PostMapping("/{id}/them-thanh-vien")
    public String themThanhVien(@PathVariable("id") Integer hoiDongId,
                                @RequestParam("giangVienId") Integer giangVienId,
                                @RequestParam(value = "vaiTro", defaultValue = "UY_VIEN") String vaiTro,
                                RedirectAttributes redirectAttributes) {
        try {
            hoiDongService.themThanhVien(hoiDongId, giangVienId, vaiTro);
            redirectAttributes.addFlashAttribute("successMessage", "Bổ nhiệm thành viên vào hội đồng thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi bổ nhiệm: " + e.getMessage());
        }
        return "redirect:/admin/hoi-dong";
    }

    @PostMapping("/xoa-thanh-vien/{id}")
    public String xoaThanhVien(@PathVariable("id") Integer thanhVienHoiDongId, RedirectAttributes redirectAttributes) {
        try {
            hoiDongService.xoaThanhVien(thanhVienHoiDongId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gỡ bỏ cán bộ khỏi hội đồng!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/hoi-dong";
    }
}
