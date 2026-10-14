package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.dto.HoiDongDto;
import com.hyx.quanlydoan.dto.LichBaoVeDto;
import com.hyx.quanlydoan.service.HoiDongService;
import com.hyx.quanlydoan.service.LichBaoVeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping({"/admin/lich-bao-ve", "/giang-vien/lich-bao-ve", "/sinh-vien/lich-bao-ve"})
public class AdminLichBaoVeController {

    private final LichBaoVeService lichBaoVeService;
    private final HoiDongService hoiDongService;

    public AdminLichBaoVeController(LichBaoVeService lichBaoVeService, HoiDongService hoiDongService) {
        this.lichBaoVeService = lichBaoVeService;
        this.hoiDongService = hoiDongService;
    }

    @GetMapping
    public String index(Model model, org.springframework.security.core.Authentication auth) {
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));

        List<LichBaoVeDto> lichList = lichBaoVeService.getAllLichBaoVe();
        List<HoiDongDto> hoiDongList = hoiDongService.getAllHoiDong();
        List<HoSoDto> hoSoDuDieuKien = isAdmin ? lichBaoVeService.getHoSoDuDieuKienBaoVe() : java.util.Collections.emptyList();

        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("lichList", lichList);
        model.addAttribute("hoiDongList", hoiDongList);
        model.addAttribute("hoSoDuDieuKien", hoSoDuDieuKien);

        return "admin/lich-bao-ve";
    }

    // ==========================================
    // REST API CHO GIAO DIỆN LỊCH TRỰC QUAN (AJAX)
    // ==========================================

    @GetMapping("/api/events")
    @ResponseBody
    public ResponseEntity<List<LichBaoVeDto>> getEventsApi() {
        return ResponseEntity.ok(lichBaoVeService.getAllLichBaoVe());
    }

    @PostMapping("/api/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ADMIN')")
    @ResponseBody
    public ResponseEntity<?> deleteApi(@PathVariable("id") Integer id) {
        Map<String, Object> res = new HashMap<>();
        try {
            lichBaoVeService.xoaLich(id);
            res.put("success", true);
            res.put("message", "Đã xóa lịch bảo vệ thành công!");
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "Không thể xóa: " + e.getMessage());
            return ResponseEntity.badRequest().body(res);
        }
    }

    // ==========================================
    // FORM TRUYỀN THỐNG (FALLBACK)
    // ==========================================

    @PostMapping({"/create", "/phan-bo"})
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ADMIN')")
    public String phanBo(@RequestParam("hoSoId") Integer hoSoId,
                         @RequestParam("hoiDongId") Integer hoiDongId,
                         @RequestParam("thoiGian") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime thoiGian,
                         @RequestParam(value = "diaDiem", required = false) String diaDiem,
                         @RequestParam(value = "ghiChu", required = false) String ghiChu,
                         RedirectAttributes redirectAttributes) {
        try {
            lichBaoVeService.phanBoSinhVienVaoHoiDong(hoSoId, hoiDongId, thoiGian, diaDiem, ghiChu);
            redirectAttributes.addFlashAttribute("successMessage", "Xếp lịch bảo vệ trước hội đồng thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xếp lịch: " + e.getMessage());
        }
        return "redirect:/admin/lich-bao-ve";
    }

    @PostMapping("/api/update/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ADMIN')")
    @ResponseBody
    public ResponseEntity<?> updateApi(@PathVariable("id") Integer id,
                                       @RequestParam(value = "hoiDongId", required = false) Integer hoiDongId,
                                       @RequestParam("thoiGian") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime thoiGian,
                                       @RequestParam(value = "diaDiem", required = false) String diaDiem,
                                       @RequestParam(value = "ghiChu", required = false) String ghiChu) {
        Map<String, Object> res = new HashMap<>();
        try {
            lichBaoVeService.capNhatLich(id, hoiDongId, thoiGian, diaDiem, ghiChu);
            res.put("success", true);
            res.put("message", "Cập nhật lịch bảo vệ thành công!");
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "Lỗi: " + e.getMessage());
            return ResponseEntity.badRequest().body(res);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ADMIN')")
    public String update(@PathVariable("id") Integer id,
                         @RequestParam(value = "hoiDongId", required = false) Integer hoiDongId,
                         @RequestParam("thoiGian") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime thoiGian,
                         @RequestParam(value = "diaDiem", required = false) String diaDiem,
                         @RequestParam(value = "ghiChu", required = false) String ghiChu,
                         RedirectAttributes redirectAttributes) {
        try {
            lichBaoVeService.capNhatLich(id, hoiDongId, thoiGian, diaDiem, ghiChu);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật lịch bảo vệ thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/lich-bao-ve";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ADMIN')")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            lichBaoVeService.xoaLich(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa lịch bảo vệ!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa: " + e.getMessage());
        }
        return "redirect:/admin/lich-bao-ve";
    }
}
