package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.KetQuaBaoVeDto;
import com.hyx.quanlydoan.dto.LichBaoVeDto;
import com.hyx.quanlydoan.service.KetQuaBaoVeService;
import com.hyx.quanlydoan.service.LichBaoVeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin/ket-qua")
public class AdminKetQuaController {

    private final KetQuaBaoVeService ketQuaBaoVeService;
    private final LichBaoVeService lichBaoVeService;

    public AdminKetQuaController(KetQuaBaoVeService ketQuaBaoVeService, LichBaoVeService lichBaoVeService) {
        this.ketQuaBaoVeService = ketQuaBaoVeService;
        this.lichBaoVeService = lichBaoVeService;
    }

    @GetMapping
    public String index(Model model) {
        List<KetQuaBaoVeDto> ketQuaList = ketQuaBaoVeService.getAllKetQua();
        List<LichBaoVeDto> lichList = lichBaoVeService.getAllLichBaoVe();

        model.addAttribute("ketQuaList", ketQuaList);
        model.addAttribute("lichList", lichList);

        // Đếm thống kê
        long soDat = ketQuaList.stream().filter(k -> "DAT".equalsIgnoreCase(k.getKetQua())).count();
        long soKhongDat = ketQuaList.stream().filter(k -> "KHONG_DAT".equalsIgnoreCase(k.getKetQua())).count();

        model.addAttribute("soDat", soDat);
        model.addAttribute("soKhongDat", soKhongDat);

        return "admin/ket-qua";
    }

    @PostMapping("/nhap-diem")
    public String nhapDiem(@RequestParam("lichBaoVeId") Integer lichBaoVeId,
                           @RequestParam("diem") BigDecimal diem,
                           @RequestParam(value = "diemHuongDan", required = false) BigDecimal diemHuongDan,
                           @RequestParam(value = "diemPhanBien", required = false) BigDecimal diemPhanBien,
                           @RequestParam(value = "nhanXet", required = false) String nhanXet,
                           @RequestParam(value = "fileKetQua", required = false) String fileKetQua,
                           RedirectAttributes redirectAttributes) {
        try {
            ketQuaBaoVeService.luuKetQua(lichBaoVeId, diemHuongDan, diemPhanBien, diem, nhanXet, fileKetQua);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu điểm và tính điểm trung bình tốt nghiệp thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể lưu điểm: " + e.getMessage());
        }

        return "redirect:/admin/ket-qua";
    }

    @PostMapping("/xoa/{id}")
    public String xoaKetQua(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            ketQuaBaoVeService.xoaKetQua(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa kết quả bảo vệ!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }

        return "redirect:/admin/ket-qua";
    }
}
