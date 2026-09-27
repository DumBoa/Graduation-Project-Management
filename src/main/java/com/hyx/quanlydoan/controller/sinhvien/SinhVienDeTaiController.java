package com.hyx.quanlydoan.controller.sinhvien;

import com.hyx.quanlydoan.dto.DeTaiDto;
import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.service.DeTaiService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/sinh-vien/de-tai")
public class SinhVienDeTaiController {

    private final DeTaiService deTaiService;
    private final SinhVienRepository sinhVienRepository;
    private final HoSoRepository hoSoRepository;

    public SinhVienDeTaiController(DeTaiService deTaiService,
                                   SinhVienRepository sinhVienRepository,
                                   HoSoRepository hoSoRepository) {
        this.deTaiService = deTaiService;
        this.sinhVienRepository = sinhVienRepository;
        this.hoSoRepository = hoSoRepository;
    }

    @GetMapping
    public String index(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isPresent()) {
            SinhVien sv = svOpt.get();
            model.addAttribute("sinhVien", sv);

            // Kiểm tra đề tài hiện tại của sinh viên
            Optional<HoSo> currentHoSo = hoSoRepository.findFirstBySinhVienOrderByNgayNopDesc(sv);
            model.addAttribute("currentHoSo", currentHoSo.orElse(null));

            // Danh sách đề tài đang mở cho đăng ký
            List<DeTaiDto> availableTopics = deTaiService.getDeTaiAvailableForRegistration();
            model.addAttribute("availableTopics", availableTopics);
        } else {
            model.addAttribute("sinhVien", null);
            model.addAttribute("currentHoSo", null);
            model.addAttribute("availableTopics", List.of());
        }

        return "sinhvien/de-tai";
    }

    @PostMapping("/dang-ky/{id}")
    public String dangKy(@PathVariable("id") Integer deTaiId,
                         Authentication auth,
                         RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin sinh viên!");
            return "redirect:/sinh-vien/de-tai";
        }

        try {
            deTaiService.dangKyDeTai(deTaiId, svOpt.get().getSinhVienId());
            redirectAttributes.addFlashAttribute("successMessage", "Đăng ký đề tài tốt nghiệp thành công! Vui lòng chuẩn bị hồ sơ theo yêu cầu.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi đăng ký đề tài: " + e.getMessage());
        }

        return "redirect:/sinh-vien/de-tai";
    }

    @PostMapping("/huy/{id}")
    public String huyDangKy(@PathVariable("id") Integer deTaiId,
                            Authentication auth,
                            RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin sinh viên!");
            return "redirect:/sinh-vien/de-tai";
        }

        try {
            deTaiService.huyDangKyDeTai(deTaiId, svOpt.get().getSinhVienId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đăng ký đề tài thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể hủy đăng ký: " + e.getMessage());
        }

        return "redirect:/sinh-vien/de-tai";
    }
}
