package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.dto.KhoaBoMonDto;
import com.hyx.quanlydoan.service.HoSoService;
import com.hyx.quanlydoan.service.KhoaBoMonService;
import com.hyx.quanlydoan.util.PaginationUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/ho-so")
public class AdminHoSoController {

    private final HoSoService hoSoService;
    private final KhoaBoMonService khoaBoMonService;

    public AdminHoSoController(HoSoService hoSoService, KhoaBoMonService khoaBoMonService) {
        this.hoSoService = hoSoService;
        this.khoaBoMonService = khoaBoMonService;
    }

    @GetMapping
    public String index(@RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "khoaId", required = false) Integer khoaId,
                        @RequestParam(value = "trangThai", required = false) String trangThai,
                        @RequestParam(value = "loai", required = false) String loai,
                        @RequestParam(value = "page", defaultValue = "1") Integer page,
                        Model model) {

        List<HoSoDto> allHoSoList = hoSoService.getAllHoSo();
        List<HoSoDto> filteredList = hoSoService.searchHoSo(keyword, khoaId, trangThai, loai);
        List<KhoaBoMonDto> khoaList = khoaBoMonService.getAllKhoaWithStats();

        // Thống kê nhanh toàn hệ thống
        long tongHoSo = allHoSoList.size();
        long choDuyetCount = allHoSoList.stream().filter(h -> "CHO_DUYET".equalsIgnoreCase(h.getTrangThai())).count();
        long daDuyetCount = allHoSoList.stream().filter(h ->
                "DA_DUYET".equalsIgnoreCase(h.getTrangThai()) ||
                "DANG_PHAN_BIEN".equalsIgnoreCase(h.getTrangThai()) ||
                "DA_PHAN_BIEN".equalsIgnoreCase(h.getTrangThai()) ||
                "CHO_BAO_VE".equalsIgnoreCase(h.getTrangThai()) ||
                "HOAN_THANH".equalsIgnoreCase(h.getTrangThai())).count();
        long yeuCauSuaCount = allHoSoList.stream().filter(h -> "YEU_CAU_CHINH_SUA".equalsIgnoreCase(h.getTrangThai())).count();

        // Phân trang 5 hồ sơ / trang
        List<HoSoDto> pagedList = PaginationUtil.paginate(filteredList, page, 5, model);

        model.addAttribute("hoSoList", pagedList);
        model.addAttribute("khoaList", khoaList);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedKhoaId", khoaId);
        model.addAttribute("selectedTrangThai", trangThai != null ? trangThai : "");
        model.addAttribute("selectedLoai", loai != null ? loai : "");

        model.addAttribute("tongHoSo", tongHoSo);
        model.addAttribute("choDuyetCount", choDuyetCount);
        model.addAttribute("daDuyetCount", daDuyetCount);
        model.addAttribute("yeuCauSuaCount", yeuCauSuaCount);

        return "admin/ho-so";
    }

    @PostMapping("/cap-nhat/{id}")
    public String capNhatTrangThai(@PathVariable("id") Integer id,
                                   @RequestParam("trangThai") String trangThai,
                                   @RequestParam(value = "diemHuongDan", required = false) java.math.BigDecimal diemHuongDan,
                                   @RequestParam(value = "ghiChu", required = false) String ghiChu,
                                   RedirectAttributes redirectAttributes) {
        try {
            hoSoService.adminCapNhatHoSo(id, trangThai, diemHuongDan, ghiChu);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ đồ án thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể cập nhật hồ sơ: " + e.getMessage());
        }
        return "redirect:/admin/ho-so";
    }

    @PostMapping("/xoa/{id}")
    public String xoaHoSo(@PathVariable("id") Integer id,
                          RedirectAttributes redirectAttributes) {
        try {
            hoSoService.xoaHoSo(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa bản ghi hồ sơ đồ án khỏi hệ thống!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa hồ sơ: " + e.getMessage());
        }
        return "redirect:/admin/ho-so";
    }
}
