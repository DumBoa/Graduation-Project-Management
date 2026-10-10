package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.GiangVienDto;
import com.hyx.quanlydoan.dto.KhoaBoMonDto;
import com.hyx.quanlydoan.service.GiangVienService;
import com.hyx.quanlydoan.service.KhoaBoMonService;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/giang-vien")
public class AdminGiangVienController {

    private final GiangVienService giangVienService;
    private final KhoaBoMonService khoaBoMonService;

    private static final List<String> HOC_VI_LIST = Arrays.asList(
            "GS.TS", "PGS.TS", "Tiến sĩ", "Thạc sĩ", "Kỹ sư", "Cử nhân"
    );

    public AdminGiangVienController(GiangVienService giangVienService, KhoaBoMonService khoaBoMonService) {
        this.giangVienService = giangVienService;
        this.khoaBoMonService = khoaBoMonService;
    }

    @GetMapping
    public String index(@RequestParam(value = "keyword", required = false) String keyword,
                        @RequestParam(value = "khoaId", required = false) Integer khoaId,
                        @RequestParam(value = "hocVi", required = false) String hocVi,
                        @RequestParam(value = "tkStatus", required = false) String tkStatus,
                        @RequestParam(value = "page", defaultValue = "1") Integer page,
                        Model model) {
        List<GiangVienDto> giangVienList = giangVienService.searchGiangVien(keyword, khoaId);

        if (hocVi != null && !hocVi.trim().isEmpty()) {
            giangVienList = giangVienList.stream().filter(g -> hocVi.equalsIgnoreCase(g.getHocVi())).toList();
        }

        if ("HOAT_DONG".equalsIgnoreCase(tkStatus)) {
            giangVienList = giangVienList.stream().filter(g -> Boolean.TRUE.equals(g.getTrangThaiTaiKhoan())).toList();
        } else if ("BI_KHOA".equalsIgnoreCase(tkStatus)) {
            giangVienList = giangVienList.stream().filter(g -> Boolean.FALSE.equals(g.getTrangThaiTaiKhoan())).toList();
        }

        List<KhoaBoMonDto> khoaList = khoaBoMonService.getAllKhoaWithStats();

        // Phân trang 5 giảng viên / trang
        List<GiangVienDto> pagedList = PaginationUtil.paginate(giangVienList, page, 5, model);

        model.addAttribute("giangVienList", pagedList);
        model.addAttribute("khoaList", khoaList);
        model.addAttribute("hocViList", HOC_VI_LIST);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("khoaId", khoaId);
        model.addAttribute("hocVi", hocVi != null ? hocVi : "");
        model.addAttribute("tkStatus", tkStatus != null ? tkStatus : "");

        if (!model.containsAttribute("newGiangVien")) {
            model.addAttribute("newGiangVien", new GiangVienDto());
        }
        return "admin/giang-vien";
    }

    // ==========================================
    // REST API CHO GIAO DIỆN HIỆN ĐẠI (AJAX)
    // ==========================================

    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<?> getGiangVienApi(@PathVariable("id") Integer id) {
        try {
            GiangVienDto dto = giangVienService.getGiangVienDtoById(id);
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
            boolean newStatus = giangVienService.toggleTrangThaiTaiKhoan(id);
            response.put("success", true);
            response.put("trangThai", newStatus);
            response.put("message", newStatus ? "Đã kích hoạt tài khoản giảng viên thành công!" : "Đã khóa tài khoản giảng viên thành công!");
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
            giangVienService.resetMatKhau(id, newPass);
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
            int count = giangVienService.bulkToggleStatus(ids, Boolean.TRUE.equals(status));
            response.put("success", true);
            response.put("count", count);
            response.put("message", "Đã " + (Boolean.TRUE.equals(status) ? "kích hoạt" : "khóa") + " tài khoản cho " + count + " giảng viên!");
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
            int[] result = giangVienService.bulkDelete(ids);
            int deleted = result[0];
            int skipped = result[1];
            response.put("success", true);
            response.put("deleted", deleted);
            response.put("skipped", skipped);
            String msg = "Đã xóa " + deleted + " giảng viên.";
            if (skipped > 0) {
                msg += " (Bỏ qua " + skipped + " giảng viên đang hướng dẫn đề tài / phản biện / hội đồng)";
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
        response.setHeader("Content-Disposition", "attachment; filename=\"DanhSachGiangVien.csv\"");

        // Ghi UTF-8 BOM để Excel tự động mở đúng tiếng Việt có dấu
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        PrintWriter writer = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        writer.println("STT,Mã GV,Họ và Tên,Học Vị,Khoa / Bộ môn,Email,Số điện thoại,Tên đăng nhập,Trạng thái tài khoản,Đề tài hướng dẫn,Đồ án phản biện,Hội đồng tham gia");

        List<GiangVienDto> list = giangVienService.getAllGiangVien();
        int index = 1;
        for (GiangVienDto gv : list) {
            writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,%d,%d\n",
                    index++,
                    escapeCsv(gv.getMaGiangVien()),
                    escapeCsv(gv.getHoTen()),
                    escapeCsv(gv.getHocVi()),
                    escapeCsv(gv.getTenKhoa() != null ? gv.getTenKhoa() : ""),
                    escapeCsv(gv.getEmail()),
                    escapeCsv(gv.getSoDienThoai() != null ? gv.getSoDienThoai() : ""),
                    escapeCsv(gv.getTenDangNhap() != null ? gv.getTenDangNhap() : ""),
                    Boolean.TRUE.equals(gv.getTrangThaiTaiKhoan()) ? "Hoạt động" : "Bị khóa",
                    gv.getSoDeTaiHuongDan(),
                    gv.getSoHoSoPhanBien(),
                    gv.getSoHoiDongThamGia()
            );
        }
        writer.flush();
    }

    @GetMapping("/sample-csv")
    public void sampleCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Mau_Import_GiangVien.csv\"");

        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        PrintWriter writer = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        writer.println("Mã GV,Họ và Tên,Học Vị,Mã Khoa,Email,Số điện thoại");
        writer.println("GV081,TS. Hoàng Quốc Bảo,Tiến sĩ,CNTT,quocbao@university.edu.vn,0912112233");
        writer.println("GV082,ThS. Phạm Ngọc Lan,Thạc sĩ,CNTT,ngoclan@university.edu.vn,0988776655");
        writer.println("GV083,PGS.TS Đỗ Minh Tuấn,PGS.TS,CNTT,minhtuan@university.edu.vn,0903445566");
        writer.flush();
    }

    @PostMapping("/import-csv")
    public String importCsv(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn một file CSV hợp lệ!");
            return "redirect:/admin/giang-vien";
        }
        try {
            int count = giangVienService.importFromCsv(file.getBytes());
            redirectAttributes.addFlashAttribute("successMessage", "Đã nhập thành công " + count + " giảng viên mới và tự động cấp tài khoản!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi nhập file: " + e.getMessage());
        }
        return "redirect:/admin/giang-vien";
    }

    private String escapeCsv(String str) {
        if (str == null) return "";
        return str.replace("\"", "\"\"");
    }

    // ==========================================
    // CÁC THAO TÁC FORM TRUYỀN THỐNG (FALLBACK)
    // ==========================================

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("newGiangVien") GiangVienDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newGiangVien", result);
            redirectAttributes.addFlashAttribute("newGiangVien", dto);
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/giang-vien";
        }

        try {
            giangVienService.createGiangVien(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm Giảng viên '" + dto.getHoTen() + "' và cấp tài khoản hệ thống thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("newGiangVien", dto);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể thêm Giảng viên: " + e.getMessage());
            redirectAttributes.addFlashAttribute("newGiangVien", dto);
        }

        return "redirect:/admin/giang-vien";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("editGiangVien") GiangVienDto dto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/giang-vien";
        }

        try {
            giangVienService.updateGiangVien(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin Giảng viên '" + dto.getHoTen() + "' thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi cập nhật: " + e.getMessage());
        }

        return "redirect:/admin/giang-vien";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            giangVienService.deleteGiangVien(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa Giảng viên và tài khoản liên kết thành công!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa Giảng viên: " + e.getMessage());
        }
        return "redirect:/admin/giang-vien";
    }
}
