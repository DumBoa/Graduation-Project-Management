package com.hyx.quanlydoan.controller.sinhvien;

import com.hyx.quanlydoan.entity.HoSo;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.repository.HoSoRepository;
import com.hyx.quanlydoan.repository.LichBaoVeRepository;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.service.KetQuaBaoVeService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/sinh-vien")
public class SinhVienDashboardController {

    private final SinhVienRepository sinhVienRepository;
    private final HoSoRepository hoSoRepository;
    private final LichBaoVeRepository lichBaoVeRepository;
    private final KetQuaBaoVeService ketQuaBaoVeService;

    public SinhVienDashboardController(SinhVienRepository sinhVienRepository,
                                       HoSoRepository hoSoRepository,
                                       LichBaoVeRepository lichBaoVeRepository,
                                       KetQuaBaoVeService ketQuaBaoVeService) {
        this.sinhVienRepository = sinhVienRepository;
        this.hoSoRepository = hoSoRepository;
        this.lichBaoVeRepository = lichBaoVeRepository;
        this.ketQuaBaoVeService = ketQuaBaoVeService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isPresent()) {
            SinhVien sv = svOpt.get();
            model.addAttribute("sinhVien", sv);
            Optional<HoSo> hoSoOpt = hoSoRepository.findFirstBySinhVienOrderByNgayNopDesc(sv);
            model.addAttribute("hoSoHienTai", hoSoOpt.orElse(null));
            if (hoSoOpt.isPresent()) {
                model.addAttribute("lichBaoVe", lichBaoVeRepository.findByHoSo(hoSoOpt.get()).orElse(null));
            } else {
                model.addAttribute("lichBaoVe", null);
            }
            model.addAttribute("ketQua", ketQuaBaoVeService.getKetQuaBySinhVien(sv.getSinhVienId()));
        } else {
            model.addAttribute("sinhVien", null);
            model.addAttribute("hoSoHienTai", null);
            model.addAttribute("lichBaoVe", null);
            model.addAttribute("ketQua", null);
        }
        return "sinhvien/dashboard";
    }
}
