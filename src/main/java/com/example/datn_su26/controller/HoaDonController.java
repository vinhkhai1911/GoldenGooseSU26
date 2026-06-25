package com.example.datn_su26.controller;

import com.example.datn_su26.service.HoaDonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/hoa-don")
public class HoaDonController {
    @Autowired
    private HoaDonService hoaDonService;

    @GetMapping
    public String danhSachHoaDon(@RequestParam(value = "trangThai", defaultValue = "TAT_CA") String trangThai, Model model) {
        // Sử dụng hàm DTO vừa tạo
        model.addAttribute("danhSachHoaDon", hoaDonService.layDanhSachDtoTheoTrangThai(trangThai));
        model.addAttribute("trangThaiHienTai", trangThai);
        return "admin/hoa-don/quan-ly-hoa-don";
    }

    @GetMapping("/{id}")
    public String chiTietHoaDon(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("hoaDon", hoaDonService.layChiTietDto(id));
        return "admin/hoa-don/chi-tiet-hoa-don";
    }

    @PostMapping("/cap-nhat-trang-thai")
    public String capNhatTrangThai(@RequestParam("idHoaDon") Integer idHoaDon,
                                   @RequestParam("trangThaiMoi") String trangThaiMoi) {
        hoaDonService.capNhatTrangThai(idHoaDon, trangThaiMoi);
        return "redirect:/admin/hoa-don/" + idHoaDon; // Cập nhật xong load lại trang chi tiết
    }
}