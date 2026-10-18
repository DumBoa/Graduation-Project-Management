package com.hyx.quanlydoan.controller.giangvien;

import com.hyx.quanlydoan.dto.DeTaiDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.service.DeTaiService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/giang-vien/de-tai")
public class GiangVienDeTaiController {

    private final DeTaiService deTaiService;
    private final GiangVienRepository giangVienRepository;

    public GiangVienDeTaiController(DeTaiService deTaiService, GiangVienRepository giangVienRepository) {
        this.deTaiService = deTaiService;
        this.giangVienRepository = giangVienRepository;
    }

    @GetMapping
    public String index(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (gvOpt.isPresent()) {
            GiangVien gv = gvOpt.get();
            List<DeTaiDto> myTopics = deTaiService.getDeTaiByGiangVien(gv.getGiangVienId());
            model.addAttribute("deTaiList", myTopics);
            model.addAttribute("giangVien", gv);
        } else {
            model.addAttribute("deTaiList", List.of());
            model.addAttribute("giangVien", null);
        }

        if (!model.containsAttribute("newDeTai")) {
            model.addAttribute("newDeTai", new DeTaiDto());
        }
        return "giangvien/de-tai";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newDeTai") DeTaiDto dto,
                         BindingResult result,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/giang-vien/de-tai";
        }

        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);
        if (gvOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy hồ sơ giảng viên của bạn!");
            return "redirect:/giang-vien/de-tai";
        }

        GiangVien gv = gvOpt.get();
        dto.setGiangVienHuongDanId(gv.getGiangVienId());
        dto.setTrangThai("CHO_DUYET"); // Đề xuất đề tài gửi bộ môn/khoa duyệt

        try {
            deTaiService.createDeTai(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đề xuất đề tài '" + dto.getTenDeTai() + "' thành công, đang chờ ban quản lý phê duyệt!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể thêm đề tài: " + e.getMessage());
        }

        return "redirect:/giang-vien/de-tai";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("editDeTai") DeTaiDto dto,
                         BindingResult result,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/giang-vien/de-tai";
        }

        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);
        if (gvOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy hồ sơ giảng viên của bạn!");
            return "redirect:/giang-vien/de-tai";
        }

        try {
            deTaiService.updateDeTaiByGiangVien(id, gvOpt.get().getGiangVienId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật đề tài thành công!");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi cập nhật đề tài: " + e.getMessage());
        }

        return "redirect:/giang-vien/de-tai";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);
        if (gvOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy hồ sơ giảng viên của bạn!");
            return "redirect:/giang-vien/de-tai";
        }

        try {
            deTaiService.deleteDeTaiByGiangVien(id, gvOpt.get().getGiangVienId());
            redirectAttributes.addFlashAttribute("successMessage", "Xóa đề tài thành công!");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa đề tài: " + e.getMessage());
        }
        return "redirect:/giang-vien/de-tai";
    }
}
