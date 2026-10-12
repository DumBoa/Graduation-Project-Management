package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.DeTaiDto;
import com.hyx.quanlydoan.dto.GiangVienDto;
import com.hyx.quanlydoan.dto.KhoaBoMonDto;
import com.hyx.quanlydoan.service.DeTaiService;
import com.hyx.quanlydoan.service.GiangVienService;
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
@RequestMapping("/admin/de-tai")
public class AdminDeTaiController {

    private final DeTaiService deTaiService;
    private final GiangVienService giangVienService;
    private final KhoaBoMonService khoaBoMonService;

    public AdminDeTaiController(DeTaiService deTaiService,
                               GiangVienService giangVienService,
                               KhoaBoMonService khoaBoMonService) {
        this.deTaiService = deTaiService;
        this.giangVienService = giangVienService;
        this.khoaBoMonService = khoaBoMonService;
    }

    @GetMapping
    public String index(@RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "trangThai", required = false) String trangThai,
                        @RequestParam(value = "khoaId", required = false) Integer khoaId,
                        @RequestParam(value = "giangVienId", required = false) Integer giangVienId,
                        @RequestParam(value = "page", defaultValue = "1") Integer page,
                        Model model) {
        List<DeTaiDto> deTaiList = deTaiService.searchDeTai(keyword, trangThai, khoaId, giangVienId);
        List<GiangVienDto> giangVienList = giangVienService.getAllGiangVien();
        List<KhoaBoMonDto> khoaList = khoaBoMonService.getAllKhoaWithStats();

        // Phân trang 5 đề tài / trang
        List<DeTaiDto> pagedList = PaginationUtil.paginate(deTaiList, page, 5, model);

        model.addAttribute("deTaiList", pagedList);
        model.addAttribute("giangVienList", giangVienList);
        model.addAttribute("khoaList", khoaList);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("trangThai", trangThai != null ? trangThai : "");
        model.addAttribute("khoaId", khoaId);
        model.addAttribute("giangVienId", giangVienId);

        if (!model.containsAttribute("newDeTai")) {
            model.addAttribute("newDeTai", new DeTaiDto());
        }
        return "admin/de-tai";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newDeTai") DeTaiDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newDeTai", result);
            redirectAttributes.addFlashAttribute("newDeTai", dto);
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/de-tai";
        }

        try {
            deTaiService.createDeTai(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm đề tài '" + dto.getTenDeTai() + "' thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("newDeTai", dto);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể thêm đề tài: " + e.getMessage());
            redirectAttributes.addFlashAttribute("newDeTai", dto);
        }

        return "redirect:/admin/de-tai";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("editDeTai") DeTaiDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/de-tai";
        }

        try {
            deTaiService.updateDeTai(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật đề tài thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi cập nhật đề tài: " + e.getMessage());
        }

        return "redirect:/admin/de-tai";
    }

    @PostMapping("/duyet/{id}")
    public String duyet(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            deTaiService.duyetDeTai(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã phê duyệt đề tài thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể duyệt đề tài: " + e.getMessage());
        }
        return "redirect:/admin/de-tai";
    }

    @PostMapping("/tu-choi/{id}")
    public String tuChoi(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            deTaiService.tuChoiDeTai(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã từ chối đề tài!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/de-tai";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            deTaiService.deleteDeTai(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa đề tài thành công!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa đề tài: " + e.getMessage());
        }
        return "redirect:/admin/de-tai";
    }
}
