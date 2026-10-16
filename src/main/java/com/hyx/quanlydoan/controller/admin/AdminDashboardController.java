package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.ThongKeDto;
import com.hyx.quanlydoan.entity.*;
import com.hyx.quanlydoan.repository.*;
import com.hyx.quanlydoan.service.ThongKeService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import com.hyx.quanlydoan.util.PaginationUtil;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final SinhVienRepository sinhVienRepository;
    private final GiangVienRepository giangVienRepository;
    private final DeTaiRepository deTaiRepository;
    private final HoiDongRepository hoiDongRepository;
    private final HoSoRepository hoSoRepository;
    private final LichBaoVeRepository lichBaoVeRepository;
    private final PhanBienRepository phanBienRepository;
    private final ThongKeService thongKeService;

    public AdminDashboardController(SinhVienRepository sinhVienRepository,
                                  GiangVienRepository giangVienRepository,
                                  DeTaiRepository deTaiRepository,
                                  HoiDongRepository hoiDongRepository,
                                  HoSoRepository hoSoRepository,
                                  LichBaoVeRepository lichBaoVeRepository,
                                  PhanBienRepository phanBienRepository,
                                  ThongKeService thongKeService) {
        this.sinhVienRepository = sinhVienRepository;
        this.giangVienRepository = giangVienRepository;
        this.deTaiRepository = deTaiRepository;
        this.hoiDongRepository = hoiDongRepository;
        this.hoSoRepository = hoSoRepository;
        this.lichBaoVeRepository = lichBaoVeRepository;
        this.phanBienRepository = phanBienRepository;
        this.thongKeService = thongKeService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(value = "page", defaultValue = "1") Integer page,
                            Model model, Authentication auth) {
        String loggedUsername = (auth != null) ? auth.getName() : "Quản trị viên";
        model.addAttribute("username", loggedUsername);
        
        ThongKeDto stats = thongKeService.getTongHopThongKe();
        model.addAttribute("stats", stats);

        // 1. Số liệu tổng quan thực tế từ Database
        long tongSinhVien = sinhVienRepository.count();
        long tongGiangVien = giangVienRepository.count();
        long tongDeTai = deTaiRepository.count();
        long tongHoiDong = hoiDongRepository.count();
        long tongHoSo = hoSoRepository.count();
        long tongLichBaoVe = lichBaoVeRepository.count();

        model.addAttribute("tongSinhVien", tongSinhVien);
        model.addAttribute("tongGiangVien", tongGiangVien);
        model.addAttribute("tongDeTai", tongDeTai);
        model.addAttribute("tongHoiDong", tongHoiDong);
        model.addAttribute("tongHoSo", tongHoSo);
        model.addAttribute("tongLichBaoVe", tongLichBaoVe);

        List<DeTai> allDeTai = deTaiRepository.findAll();
        List<HoSo> allHoSo = hoSoRepository.findAll();
        List<LichBaoVe> allLich = lichBaoVeRepository.findAll();
        List<PhanBien> allPhanBien = phanBienRepository.findAll();

        // 2. Thống kê tiến độ các giai đoạn đồ án thực tế
        long proposalCount = allDeTai.stream()
                .filter(d -> "CHO_DUYET".equalsIgnoreCase(d.getTrangThai()) || "MOI_TAO".equalsIgnoreCase(d.getTrangThai()))
                .count();
        long developmentCount = allDeTai.stream()
                .filter(d -> "DANG_THUC_HIEN".equalsIgnoreCase(d.getTrangThai())
                        || "DA_DUYET".equalsIgnoreCase(d.getTrangThai())
                        || "DA_DANG_KY".equalsIgnoreCase(d.getTrangThai()))
                .count();
        long reviewCount = allHoSo.stream()
                .filter(h -> "DANG_PHAN_BIEN".equalsIgnoreCase(h.getTrangThai())
                        || "DA_PHAN_BIEN".equalsIgnoreCase(h.getTrangThai())
                        || "YEU_CAU_CHINH_SUA".equalsIgnoreCase(h.getTrangThai()))
                .count();
        long defenseReadyCount = allLich.size() > 0
                ? allLich.size()
                : allHoSo.stream().filter(h -> "DA_PHAN_BIEN".equalsIgnoreCase(h.getTrangThai())
                        || "CHO_BAO_VE".equalsIgnoreCase(h.getTrangThai())
                        || "HOAN_THANH".equalsIgnoreCase(h.getTrangThai())).count();
        long completedCount = allDeTai.stream().filter(d -> "HOAN_THANH".equalsIgnoreCase(d.getTrangThai())).count();

        model.addAttribute("proposalCount", proposalCount);
        model.addAttribute("developmentCount", developmentCount);
        model.addAttribute("reviewCount", reviewCount);
        model.addAttribute("defenseReadyCount", defenseReadyCount);

        long totalPipeline = allDeTai.size() > 0 ? allDeTai.size() : (proposalCount + developmentCount + reviewCount + defenseReadyCount);
        long onPlan = developmentCount + defenseReadyCount + completedCount;
        long onPlanPercent = totalPipeline > 0 ? Math.min(100, Math.round((double) onPlan * 100 / totalPipeline)) : 0;
        model.addAttribute("onPlanPercent", onPlanPercent);

        // 3. Nhiệm vụ học vụ cần xử lý thực tế
        long deTaiChoDuyetCount = proposalCount;
        long hoSoChoDuyetCount = allHoSo.stream()
                .filter(h -> "CHO_DUYET".equalsIgnoreCase(h.getTrangThai()) || "YEU_CAU_CHINH_SUA".equalsIgnoreCase(h.getTrangThai()))
                .count();
        long phanBienChuaChamCount = allPhanBien.stream().filter(pb -> pb.getDiem() == null).count();

        model.addAttribute("deTaiChoDuyetCount", deTaiChoDuyetCount);
        model.addAttribute("hoSoChoDuyetCount", hoSoChoDuyetCount);
        model.addAttribute("phanBienChuaChamCount", phanBienChuaChamCount);

        // 4. Lịch bảo vệ thực tế
        model.addAttribute("danhSachLichBaoVe", allLich);

        // 5. Ánh xạ Đề tài kèm thông tin Sinh viên từ Hồ sơ
        Map<Integer, String> deTaiSinhVienMap = new HashMap<>();
        for (HoSo hs : allHoSo) {
            if (hs.getDeTai() != null && hs.getSinhVien() != null) {
                deTaiSinhVienMap.put(hs.getDeTai().getDeTaiId(), hs.getSinhVien().getHoTen() + " (" + hs.getSinhVien().getMaSinhVien() + ")");
            }
        }
        model.addAttribute("deTaiSinhVienMap", deTaiSinhVienMap);

        // Phân trang 5 đề tài / trang cho bảng danh sách đề tài ở Dashboard
        List<DeTai> pagedDeTai = PaginationUtil.paginate(allDeTai, page, 5, model);
        model.addAttribute("danhSachDeTai", pagedDeTai);

        return "admin/dashboard";
    }
}
