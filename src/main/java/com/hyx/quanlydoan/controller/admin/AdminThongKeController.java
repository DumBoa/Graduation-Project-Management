package com.hyx.quanlydoan.controller.admin;

import com.hyx.quanlydoan.dto.ThongKeDto;
import com.hyx.quanlydoan.service.ThongKeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/thong-ke")
public class AdminThongKeController {

    private final ThongKeService thongKeService;

    public AdminThongKeController(ThongKeService thongKeService) {
        this.thongKeService = thongKeService;
    }

    @GetMapping
    public String index(Model model) {
        ThongKeDto thongKe = thongKeService.getTongHopThongKe();
        model.addAttribute("thongKe", thongKe);
        return "admin/thong-ke";
    }
}
