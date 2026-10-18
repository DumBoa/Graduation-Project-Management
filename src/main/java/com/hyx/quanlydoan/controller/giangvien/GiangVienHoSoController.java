package com.hyx.quanlydoan.controller.giangvien;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.service.HoSoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/giang-vien/ho-so")
public class GiangVienHoSoController {

    private final HoSoService hoSoService;
    private final GiangVienRepository giangVienRepository;

    public GiangVienHoSoController(HoSoService hoSoService, GiangVienRepository giangVienRepository) {
        this.hoSoService = hoSoService;
        this.giangVienRepository = giangVienRepository;
    }

    @GetMapping
    public String index(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (gvOpt.isPresent()) {
            GiangVien gv = gvOpt.get();
            // Nghiệp vụ UC6: Giảng viên hướng dẫn CHỈ XEM và DUYỆT hồ sơ của sinh viên thuộc đề tài mình hướng dẫn
            List<HoSoDto> myHoSo = hoSoService.getHoSoByGiangVienHuongDan(gv.getGiangVienId());

            model.addAttribute("hoSoList", myHoSo);
            model.addAttribute("myHoSoCount", myHoSo.size());
            model.addAttribute("giangVien", gv);
        } else {
            model.addAttribute("hoSoList", List.of());
            model.addAttribute("myHoSoCount", 0);
            model.addAttribute("giangVien", null);
        }

        return "giangvien/ho-so";
    }

    @PostMapping("/duyet/{id}")
    public String duyet(@PathVariable("id") Integer hoSoId,
                        @RequestParam(value = "diemHuongDan", required = false) BigDecimal diemHuongDan,
                        @RequestParam(value = "ghiChu", required = false) String ghiChu,
                        Authentication auth,
                        RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (gvOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy hồ sơ giảng viên của bạn!");
            return "redirect:/giang-vien/ho-so";
        }

        try {
            hoSoService.duyetHoSo(hoSoId, gvOpt.get().getGiangVienId(), diemHuongDan, ghiChu);
            redirectAttributes.addFlashAttribute("successMessage", "Duyệt hồ sơ và lưu điểm hướng dẫn thành công! Sinh viên đủ điều kiện sang giai đoạn phản biện.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể duyệt hồ sơ: " + e.getMessage());
        }

        return "redirect:/giang-vien/ho-so";
    }

    @PostMapping("/yeu-cau-sua/{id}")
    public String yeuCauSua(@PathVariable("id") Integer hoSoId,
                            @RequestParam("ghiChu") String ghiChu,
                            Authentication auth,
                            RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (gvOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy hồ sơ giảng viên của bạn!");
            return "redirect:/giang-vien/ho-so";
        }

        try {
            hoSoService.yeuCauChinhSua(hoSoId, gvOpt.get().getGiangVienId(), ghiChu);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gửi yêu cầu chỉnh sửa hồ sơ kèm nhận xét tới sinh viên!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể gửi yêu cầu chỉnh sửa: " + e.getMessage());
        }

        return "redirect:/giang-vien/ho-so";
    }
}
