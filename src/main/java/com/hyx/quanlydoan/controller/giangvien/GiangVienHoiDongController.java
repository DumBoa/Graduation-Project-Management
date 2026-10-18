package com.hyx.quanlydoan.controller.giangvien;

import com.hyx.quanlydoan.dto.HoiDongDto;
import com.hyx.quanlydoan.dto.LichBaoVeDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.service.HoiDongService;
import com.hyx.quanlydoan.service.KetQuaBaoVeService;
import com.hyx.quanlydoan.service.LichBaoVeService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/giang-vien/hoi-dong")
public class GiangVienHoiDongController {

    private final HoiDongService hoiDongService;
    private final LichBaoVeService lichBaoVeService;
    private final KetQuaBaoVeService ketQuaBaoVeService;
    private final GiangVienRepository giangVienRepository;

    public GiangVienHoiDongController(HoiDongService hoiDongService,
                                     LichBaoVeService lichBaoVeService,
                                     KetQuaBaoVeService ketQuaBaoVeService,
                                     GiangVienRepository giangVienRepository) {
        this.hoiDongService = hoiDongService;
        this.lichBaoVeService = lichBaoVeService;
        this.ketQuaBaoVeService = ketQuaBaoVeService;
        this.giangVienRepository = giangVienRepository;
    }

    @GetMapping
    public String index(@RequestParam(value = "hoiDongId", required = false) Integer selectedHoiDongId,
                        Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (gvOpt.isPresent()) {
            GiangVien gv = gvOpt.get();
            model.addAttribute("giangVien", gv);

            // Lấy danh sách hội đồng mà giảng viên được phân công làm thành viên
            List<HoiDongDto> myCouncils = hoiDongService.getHoiDongByGiangVien(gv.getGiangVienId());
            model.addAttribute("myCouncils", myCouncils);

            Integer activeId = selectedHoiDongId;
            if (activeId == null && !myCouncils.isEmpty()) {
                activeId = myCouncils.get(0).getHoiDongId();
            }

            model.addAttribute("selectedHoiDongId", activeId);

            if (activeId != null) {
                final Integer currentActiveId = activeId;
                HoiDongDto activeCouncil = myCouncils.stream()
                        .filter(c -> c.getHoiDongId().equals(currentActiveId))
                        .findFirst()
                        .orElse(null);

                String myRole = activeCouncil != null && activeCouncil.getVaiTroCuaToi() != null
                        ? activeCouncil.getVaiTroCuaToi() : "UY_VIEN";
                // Phân quyền theo Use Case: Thư ký hoặc Chủ tịch được nhập/cập nhật điểm và biên bản
                boolean canGrade = "CHU_TICH".equalsIgnoreCase(myRole) || "THU_KY".equalsIgnoreCase(myRole);

                List<LichBaoVeDto> schedule = lichBaoVeService.getLichByHoiDong(activeId);
                model.addAttribute("activeCouncil", activeCouncil);
                model.addAttribute("myRoleInCouncil", myRole);
                model.addAttribute("canGrade", canGrade);
                model.addAttribute("schedule", schedule);
            } else {
                model.addAttribute("activeCouncil", null);
                model.addAttribute("myRoleInCouncil", "UY_VIEN");
                model.addAttribute("canGrade", false);
                model.addAttribute("schedule", List.of());
            }
        } else {
            model.addAttribute("giangVien", null);
            model.addAttribute("myCouncils", List.of());
            model.addAttribute("activeCouncil", null);
            model.addAttribute("myRoleInCouncil", "UY_VIEN");
            model.addAttribute("canGrade", false);
            model.addAttribute("schedule", List.of());
        }

        return "giangvien/hoi-dong";
    }

    @PostMapping("/nhap-diem")
    public String nhapDiem(@RequestParam("lichBaoVeId") Integer lichBaoVeId,
                           @RequestParam("hoiDongId") Integer hoiDongId,
                           @RequestParam("diem") BigDecimal diem,
                           @RequestParam(value = "diemHuongDan", required = false) BigDecimal diemHuongDan,
                           @RequestParam(value = "diemPhanBien", required = false) BigDecimal diemPhanBien,
                           @RequestParam(value = "nhanXet", required = false) String nhanXet,
                           @RequestParam(value = "fileKetQua", required = false) String fileKetQua,
                           Authentication auth,
                           RedirectAttributes redirectAttributes) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);
        if (gvOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin giảng viên!");
            return "redirect:/giang-vien/hoi-dong";
        }

        GiangVien gv = gvOpt.get();
        List<HoiDongDto> myCouncils = hoiDongService.getHoiDongByGiangVien(gv.getGiangVienId());
        HoiDongDto targetCouncil = myCouncils.stream()
                .filter(c -> c.getHoiDongId().equals(hoiDongId))
                .findFirst()
                .orElse(null);

        if (targetCouncil == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bạn không thuộc hội đồng bảo vệ này!");
            return "redirect:/giang-vien/hoi-dong";
        }

        String role = targetCouncil.getVaiTroCuaToi();
        if (!"CHU_TICH".equalsIgnoreCase(role) && !"THU_KY".equalsIgnoreCase(role)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Chỉ Thư ký hoặc Chủ tịch hội đồng mới có quyền nhập điểm và biên bản kết quả bảo vệ!");
            return "redirect:/giang-vien/hoi-dong?hoiDongId=" + hoiDongId;
        }

        try {
            ketQuaBaoVeService.luuKetQua(lichBaoVeId, diemHuongDan, diemPhanBien, diem, nhanXet, fileKetQua);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu điểm bảo vệ và tính điểm tổng kết ĐATN thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }

        return "redirect:/giang-vien/hoi-dong?hoiDongId=" + hoiDongId;
    }
}
