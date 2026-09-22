package com.example.datn_su26.controller;

import com.example.datn_su26.entity.CauHinhVanChuyen;
import com.example.datn_su26.repository.CauHinhVanChuyenRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/cau-hinh-van-chuyen")
public class ShippingConfigurationController {
    private final CauHinhVanChuyenRepository repository;
    public ShippingConfigurationController(CauHinhVanChuyenRepository repository) { this.repository = repository; }
    @GetMapping public String index(Model model) { model.addAttribute("configs", repository.findAllByOrderByIdAsc()); return "admin/cau-hinh-van-chuyen/index"; }
    @PostMapping("/{id}")
    public String update(@PathVariable Integer id, @RequestParam BigDecimal phiTieuChuan, @RequestParam BigDecimal phiGiaoNhanh,
                         @RequestParam Integer soNgayToiThieu, @RequestParam Integer soNgayToiDa,
                         @RequestParam(defaultValue = "false") boolean trangThai, RedirectAttributes redirectAttributes) {
        CauHinhVanChuyen config = repository.findById(id).orElse(null);
        if (config == null || phiTieuChuan.signum() < 0 || phiGiaoNhanh.signum() < 0 || soNgayToiThieu < 1 || soNgayToiDa < soNgayToiThieu) {
            redirectAttributes.addFlashAttribute("error", "Cấu hình phí hoặc thời gian giao không hợp lệ."); return "redirect:/admin/cau-hinh-van-chuyen";
        }
        config.setPhiTieuChuan(phiTieuChuan); config.setPhiGiaoNhanh(phiGiaoNhanh);
        config.setSoNgayToiThieu(soNgayToiThieu); config.setSoNgayToiDa(soNgayToiDa); config.setTrangThai(trangThai);
        repository.save(config); redirectAttributes.addFlashAttribute("success", "Đã cập nhật cấu hình vận chuyển.");
        return "redirect:/admin/cau-hinh-van-chuyen";
    }
}
