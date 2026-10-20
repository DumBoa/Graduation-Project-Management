package com.hyx.quanlydoan.controller.sinhvien;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.service.HoSoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/sinh-vien/ho-so")
public class SinhVienHoSoController {

    private final HoSoService hoSoService;
    private final SinhVienRepository sinhVienRepository;

    public SinhVienHoSoController(HoSoService hoSoService, SinhVienRepository sinhVienRepository) {
        this.hoSoService = hoSoService;
        this.sinhVienRepository = sinhVienRepository;
    }

    @GetMapping
    public String index(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isPresent()) {
            SinhVien sv = svOpt.get();
            model.addAttribute("sinhVien", sv);
            HoSoDto hoSo = hoSoService.getLatestHoSoBySinhVien(sv.getSinhVienId());
            model.addAttribute("hoSo", hoSo);
        } else {
            model.addAttribute("sinhVien", null);
            model.addAttribute("hoSo", null);
        }

        return "sinhvien/ho-so";
    }

    @PostMapping("/nop")
    public String nopHoSo(@RequestParam(value = "loai", defaultValue = "DO_AN") String loai,
                          @RequestParam("filePath") String filePath,
                          @RequestParam(value = "ghiChu", required = false) String ghiChu,
                          Authentication auth,
                          RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy hồ sơ sinh viên của bạn!");
            return "redirect:/sinh-vien/ho-so";
        }

        try {
            hoSoService.nopHoSo(svOpt.get().getSinhVienId(), loai, filePath, ghiChu);
            redirectAttributes.addFlashAttribute("successMessage", "Nộp hồ sơ báo cáo đồ án thành công! Vui lòng chờ GVHD xem xét và phê duyệt.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi nộp hồ sơ: " + e.getMessage());
        }

        return "redirect:/sinh-vien/ho-so";
    }

    @PostMapping("/cap-nhat/{id}")
    public String capNhatHoSo(@PathVariable("id") Integer id,
                             @RequestParam("filePath") String filePath,
                             @RequestParam(value = "ghiChu", required = false) String ghiChu,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin sinh viên của bạn!");
            return "redirect:/sinh-vien/ho-so";
        }

        try {
            hoSoService.capNhatHoSo(id, svOpt.get().getSinhVienId(), filePath, ghiChu);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật và nộp lại báo cáo thành công!");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi cập nhật hồ sơ: " + e.getMessage());
        }

        return "redirect:/sinh-vien/ho-so";
    }
}
