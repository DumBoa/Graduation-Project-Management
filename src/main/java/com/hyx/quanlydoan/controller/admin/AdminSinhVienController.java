package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.KhoaBoMonDto;
import com.hyx.quanlydoan.dto.SinhVienDto;
import com.hyx.quanlydoan.service.KhoaBoMonService;
import com.hyx.quanlydoan.service.SinhVienService;
import com.hyx.quanlydoan.util.PaginationUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/sinh-vien")
public class AdminSinhVienController {

    private final SinhVienService sinhVienService;
    private final KhoaBoMonService khoaBoMonService;

    public AdminSinhVienController(SinhVienService sinhVienService, KhoaBoMonService khoaBoMonService) {
        this.sinhVienService = sinhVienService;
        this.khoaBoMonService = khoaBoMonService;
    }

    @GetMapping
    public String index(@RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "khoaId", required = false) Integer khoaId,
                        @RequestParam(value = "deTaiStatus", required = false) String deTaiStatus,
                        @RequestParam(value = "tkStatus", required = false) String tkStatus,
                        @RequestParam(value = "page", defaultValue = "1") Integer page,
                        Model model) {
        List<SinhVienDto> allList = sinhVienService.getAllSinhVien();

        // Tính toán các thẻ metrics dựa trên tổng thể
        long totalSv = allList.size();
        long coDeTai = allList.stream().filter(s -> s.getTenDeTai() != null).count();
        long chuaCoDeTai = totalSv - coDeTai;
        long tkHoatDong = allList.stream().filter(s -> Boolean.TRUE.equals(s.getTrangThaiTaiKhoan())).count();

        // Lọc danh sách theo tiêu chí
        List<SinhVienDto> sinhVienList = sinhVienService.searchSinhVien(keyword, khoaId);

        if ("CO_DE_TAI".equalsIgnoreCase(deTaiStatus)) {
            sinhVienList = sinhVienList.stream().filter(s -> s.getTenDeTai() != null).toList();
        } else if ("CHUA_CO".equalsIgnoreCase(deTaiStatus)) {
            sinhVienList = sinhVienList.stream().filter(s -> s.getTenDeTai() == null).toList();
        }

        if ("HOAT_DONG".equalsIgnoreCase(tkStatus)) {
            sinhVienList = sinhVienList.stream().filter(s -> Boolean.TRUE.equals(s.getTrangThaiTaiKhoan())).toList();
        } else if ("BI_KHOA".equalsIgnoreCase(tkStatus)) {
            sinhVienList = sinhVienList.stream().filter(s -> Boolean.FALSE.equals(s.getTrangThaiTaiKhoan())).toList();
        }

        List<KhoaBoMonDto> khoaList = khoaBoMonService.getAllKhoaWithStats();

        // Phân trang 5 sinh viên / trang
        List<SinhVienDto> pagedList = PaginationUtil.paginate(sinhVienList, page, 5, model);

        model.addAttribute("sinhVienList", pagedList);
        model.addAttribute("khoaList", khoaList);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("khoaId", khoaId);
        model.addAttribute("deTaiStatus", deTaiStatus != null ? deTaiStatus : "");
        model.addAttribute("tkStatus", tkStatus != null ? tkStatus : "");

        model.addAttribute("totalSv", totalSv);
        model.addAttribute("coDeTai", coDeTai);
        model.addAttribute("chuaCoDeTai", chuaCoDeTai);
        model.addAttribute("tkHoatDong", tkHoatDong);

        if (!model.containsAttribute("newSinhVien")) {
            model.addAttribute("newSinhVien", new SinhVienDto());
        }
        return "admin/sinh-vien";
    }

    // ==========================================
    // REST API CHO GIAO DIỆN HIỆN ĐẠI (AJAX)
    // ==========================================

    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<?> getSinhVienApi(@PathVariable("id") Integer id) {
        try {
            SinhVienDto dto = sinhVienService.getSinhVienDtoById(id);
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            Map<String, Object> res = new HashMap<>();
            res.put("success", false);
            res.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(res);
        }
    }

    @PostMapping("/api/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatusApi(@PathVariable("id") Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean newStatus = sinhVienService.toggleTrangThaiTaiKhoan(id);
            response.put("success", true);
            response.put("trangThai", newStatus);
            response.put("message", newStatus ? "Đã kích hoạt tài khoản thành công!" : "Đã khóa tài khoản thành công!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/reset-password/{id}")
    @ResponseBody
    public ResponseEntity<?> resetPasswordApi(@PathVariable("id") Integer id,
                                             @RequestBody(required = false) Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String newPass = (body != null && body.containsKey("password")) ? body.get("password") : "123456";
            sinhVienService.resetMatKhau(id, newPass);
            response.put("success", true);
            response.put("message", "Đã đặt lại mật khẩu về mặc định (" + newPass + ") thành công!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Không thể đặt lại mật khẩu: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/bulk-status")
    @ResponseBody
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> bulkStatusApi(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Integer> ids = (List<Integer>) payload.get("ids");
            Boolean status = (Boolean) payload.get("status");
            int count = sinhVienService.bulkToggleStatus(ids, Boolean.TRUE.equals(status));
            response.put("success", true);
            response.put("count", count);
            response.put("message", "Đã " + (Boolean.TRUE.equals(status) ? "kích hoạt" : "khóa") + " tài khoản cho " + count + " sinh viên!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Thao tác thất bại: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/api/bulk-delete")
    @ResponseBody
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> bulkDeleteApi(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Integer> ids = (List<Integer>) payload.get("ids");
            int[] result = sinhVienService.bulkDelete(ids);
            int deleted = result[0];
            int skipped = result[1];
            response.put("success", true);
            response.put("deleted", deleted);
            response.put("skipped", skipped);
            String msg = "Đã xóa " + deleted + " sinh viên.";
            if (skipped > 0) {
                msg += " (Bỏ qua " + skipped + " sinh viên do đã nộp hồ sơ/đồ án)";
            }
            response.put("message", msg);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Không thể xóa: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ==========================================
    // NHẬP / XUẤT CSV (EXCEL TƯƠNG THÍCH)
    // ==========================================

    @GetMapping("/export-csv")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"DanhSachSinhVien.csv\"");

        // Ghi UTF-8 BOM để Excel tự động mở đúng tiếng Việt có dấu
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        PrintWriter writer = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        writer.println("STT,Mã SV,Họ và Tên,Lớp,Khoa / Bộ môn,Email,Số điện thoại,Tên đăng nhập,Trạng thái tài khoản,Tên đề tài,Trạng thái hồ sơ");

        List<SinhVienDto> list = sinhVienService.getAllSinhVien();
        int index = 1;
        for (SinhVienDto sv : list) {
            writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                    index++,
                    escapeCsv(sv.getMaSinhVien()),
                    escapeCsv(sv.getHoTen()),
                    escapeCsv(sv.getLop() != null ? sv.getLop() : ""),
                    escapeCsv(sv.getTenKhoa() != null ? sv.getTenKhoa() : ""),
                    escapeCsv(sv.getEmail()),
                    escapeCsv(sv.getSoDienThoai() != null ? sv.getSoDienThoai() : ""),
                    escapeCsv(sv.getTenDangNhap() != null ? sv.getTenDangNhap() : ""),
                    Boolean.TRUE.equals(sv.getTrangThaiTaiKhoan()) ? "Hoạt động" : "Bị khóa",
                    escapeCsv(sv.getTenDeTai() != null ? sv.getTenDeTai() : "Chưa có đề tài"),
                    escapeCsv(sv.getTrangThaiHoSo() != null ? sv.getTrangThaiHoSo() : "Chưa nộp")
            );
        }
        writer.flush();
    }

    @GetMapping("/sample-csv")
    public void sampleCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Mau_Import_SinhVien.csv\"");

        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        PrintWriter writer = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        writer.println("Mã SV,Họ và Tên,Lớp,Mã Khoa,Email,Số điện thoại");
        writer.println("20210091,Nguyễn Thành Đạt,CNTT-K15,CNTT,thanhdat@student.edu.vn,0987654321");
        writer.println("20210092,Trần Thị Thu Mai,KTPM-K15,CNTT,thumai@student.edu.vn,0912345678");
        writer.println("20210093,Lê Hoàng Nam,HTTT-K15,CNTT,hoangnam@student.edu.vn,0933557799");
        writer.flush();
    }

    @PostMapping("/import-csv")
    public String importCsv(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn một file CSV hợp lệ!");
            return "redirect:/admin/sinh-vien";
        }
        try {
            int count = sinhVienService.importFromCsv(file.getBytes());
            redirectAttributes.addFlashAttribute("successMessage", "Đã nhập thành công " + count + " sinh viên mới và tự động cấp tài khoản!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi nhập file: " + e.getMessage());
        }
        return "redirect:/admin/sinh-vien";
    }

    private String escapeCsv(String str) {
        if (str == null) return "";
        return str.replace("\"", "\"\"");
    }

    // ==========================================
    // CÁC THAO TÁC FORM TRUYỀN THỐNG (FALLBACK)
    // ==========================================

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newSinhVien") SinhVienDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newSinhVien", result);
            redirectAttributes.addFlashAttribute("newSinhVien", dto);
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/sinh-vien";
        }

        try {
            sinhVienService.createSinhVien(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm Sinh viên '" + dto.getHoTen() + "' và cấp tài khoản hệ thống thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("newSinhVien", dto);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể thêm Sinh viên: " + e.getMessage());
            redirectAttributes.addFlashAttribute("newSinhVien", dto);
        }

        return "redirect:/admin/sinh-vien";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("editSinhVien") SinhVienDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/sinh-vien";
        }

        try {
            sinhVienService.updateSinhVien(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin Sinh viên '" + dto.getHoTen() + "' thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi cập nhật: " + e.getMessage());
        }

        return "redirect:/admin/sinh-vien";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            sinhVienService.deleteSinhVien(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa Sinh viên và tài khoản liên kết thành công!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa Sinh viên: " + e.getMessage());
        }
        return "redirect:/admin/sinh-vien";
    }
}
