package com.hyx.quanlydoan.controller.sinhvien;

import com.hyx.quanlydoan.dto.KetQuaBaoVeDto;
import com.hyx.quanlydoan.entity.SinhVien;
import com.hyx.quanlydoan.repository.SinhVienRepository;
import com.hyx.quanlydoan.service.KetQuaBaoVeService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/sinh-vien/ket-qua")
public class SinhVienKetQuaController {

    private final KetQuaBaoVeService ketQuaBaoVeService;
    private final SinhVienRepository sinhVienRepository;

    public SinhVienKetQuaController(KetQuaBaoVeService ketQuaBaoVeService, SinhVienRepository sinhVienRepository) {
        this.ketQuaBaoVeService = ketQuaBaoVeService;
        this.sinhVienRepository = sinhVienRepository;
    }

    @GetMapping
    public String index(Model model, Authentication auth) {
        String username = auth != null ? auth.getName() : "";
        Optional<SinhVien> svOpt = sinhVienRepository.findByTaiKhoan_TenDangNhap(username);

        if (svOpt.isPresent()) {
            SinhVien sv = svOpt.get();
            model.addAttribute("sinhVien", sv);
            KetQuaBaoVeDto ketQua = ketQuaBaoVeService.getKetQuaBySinhVien(sv.getSinhVienId());
            model.addAttribute("ketQua", ketQua);
        } else {
            model.addAttribute("sinhVien", null);
            model.addAttribute("ketQua", null);
        }

        return "sinhvien/ket-qua";
    }
}
