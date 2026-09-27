package com.hyx.quanlydoan.controller.giangvien;

import com.hyx.quanlydoan.dto.DeTaiDto;
import com.hyx.quanlydoan.dto.HoSoDto;
import com.hyx.quanlydoan.entity.GiangVien;
import com.hyx.quanlydoan.repository.DeTaiRepository;
import com.hyx.quanlydoan.repository.GiangVienRepository;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.PhanBienRepository;
import com.hyx.quanlydoan.service.DeTaiService;
import com.hyx.quanlydoan.service.HoSoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/giang-vien")
public class GiangVienDashboardController {

    private final GiangVienRepository giangVienRepository;
    private final DeTaiRepository deTaiRepository;
    private final HoSoRepository hoSoRepository;
    private final PhanBienRepository phanBienRepository;
    private final DeTaiService deTaiService;
    private final HoSoService hoSoService;
    private final com.hyx.quanlydoan.service.HoiDongService hoiDongService;

    public GiangVienDashboardController(GiangVienRepository giangVienRepository,
                                        DeTaiRepository deTaiRepository,
                                        HoSoRepository hoSoRepository,
                                        PhanBienRepository phanBienRepository,
                                        DeTaiService deTaiService,
                                        HoSoService hoSoService,
                                        com.hyx.quanlydoan.service.HoiDongService hoiDongService) {
        this.giangVienRepository = giangVienRepository;
        this.deTaiRepository = deTaiRepository;
        this.hoSoRepository = hoSoRepository;
        this.phanBienRepository = phanBienRepository;
        this.deTaiService = deTaiService;
        this.hoSoService = hoSoService;
        this.hoiDongService = hoiDongService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<GiangVien> gvOpt = giangVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (gvOpt.isPresent()) {
            GiangVien gv = gvOpt.get();
            model.addAttribute("giangVien", gv);

            // 1. Vai trò GV Hướng dẫn: Chỉ lấy đề tài do mình hướng dẫn
            List<DeTaiDto> myTopics = deTaiService.getDeTaiByGiangVien(gv.getGiangVienId());
            model.addAttribute("deTaiList", myTopics);
            model.addAttribute("soDeTaiHuongDan", myTopics.size());

            // 2. Vai trò GV Hướng dẫn: Chỉ lấy hồ sơ của sinh viên thuộc đề tài mình hướng dẫn
            List<HoSoDto> myHoSo = hoSoService.getHoSoByGiangVienHuongDan(gv.getGiangVienId());
            List<HoSoDto> myPending = myHoSo.stream()
                    .filter(h -> "CHO_DUYET".equalsIgnoreCase(h.getTrangThai()))
                    .toList();

            model.addAttribute("hoSoChoDuyetList", myPending);
            model.addAttribute("soHoSoChoDuyet", myPending.size());

            // 3. Vai trò GV Phản biện: Chỉ lấy hồ sơ được admin phân công cho giảng viên này phản biện
            var phanBienList = phanBienRepository.findByGiangVien(gv);
            long soPhanBienChoCham = phanBienList.stream().filter(p -> p.getDiem() == null).count();
            model.addAttribute("soHoSoPhanBien", phanBienList.size());
            model.addAttribute("soPhanBienChoCham", soPhanBienChoCham);

            // 4. Vai trò Thành viên Hội đồng: Lấy các hội đồng mà giảng viên được chỉ định tham gia kèm vai trò
            var myCouncils = hoiDongService.getHoiDongByGiangVien(gv.getGiangVienId());
            model.addAttribute("myCouncils", myCouncils);
            model.addAttribute("soHoiDong", myCouncils.size());
            model.addAttribute("soHoSoDuyet", hoSoRepository.findByNguoiDuyet(gv).size());
        } else {
            model.addAttribute("giangVien", null);
            model.addAttribute("deTaiList", List.of());
            model.addAttribute("hoSoChoDuyetList", List.of());
            model.addAttribute("myCouncils", List.of());
            model.addAttribute("soDeTaiHuongDan", 0);
            model.addAttribute("soHoSoChoDuyet", 0);
            model.addAttribute("soHoSoPhanBien", 0);
            model.addAttribute("soPhanBienChoCham", 0);
            model.addAttribute("soHoiDong", 0);
            model.addAttribute("soHoSoDuyet", 0);
        }
        return "giangvien/dashboard";
    }
}
