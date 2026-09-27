package com.hyx.quanlydoan.controller.giangvien;

import com.hyx.quanlydoan.dto.PhanBienDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.service.PhanBienService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/giang-vien/phan-bien")
public class GiangVienPhanBienController {

    private final PhanBienService phanBienService;
    private final GiangVienRepository giangVienRepository;

    public GiangVienPhanBienController(PhanBienService phanBienService, GiangVienRepository giangVienRepository) {
        this.phanBienService = phanBienService;
        this.giangVienRepository = giangVienRepository;
    }

    @GetMapping
    public String index(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (gvOpt.isPresent()) {
            GiangVien gv = gvOpt.get();
            List<PhanBienDto> list = phanBienService.getPhanBienByGiangVien(gv.getGiangVienId());
            model.addAttribute("phanBienList", list);
            model.addAttribute("giangVien", gv);
        } else {
            model.addAttribute("phanBienList", List.of());
            model.addAttribute("giangVien", null);
        }

        return "giangvien/phan-bien";
    }

    @PostMapping("/cham-diem/{id}")
    public String chamDiem(@PathVariable("id") Integer id,
                           @RequestParam("diem") BigDecimal diem,
                           @RequestParam(value = "nhanXet", required = false) String nhanXet,
                           @RequestParam(value = "filePhanBien", required = false) String filePhanBien,
                           Authentication auth,
                           RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);
        if (gvOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy hồ sơ giảng viên của bạn!");
            return "redirect:/giang-vien/phan-bien";
        }

        try {
            phanBienService.chamDiemPhanBien(id, gvOpt.get().getGiangVienId(), diem, nhanXet, filePhanBien);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu kết quả chấm phản biện thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể lưu điểm phản biện: " + e.getMessage());
        }

        return "redirect:/giang-vien/phan-bien";
    }
}
