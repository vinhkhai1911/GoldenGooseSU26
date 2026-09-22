package com.example.datn_su26.controller;

import com.example.datn_su26.entity.LichSuKho;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.SanPhamHoanTra;
import com.example.datn_su26.repository.LichSuKhoRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamHoanTraRepository;
import com.example.datn_su26.service.InventoryHistoryService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/quan-ly-kho")
public class QuanLyKhoController {

    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final LichSuKhoRepository lichSuKhoRepository;
    private final SanPhamHoanTraRepository sanPhamHoanTraRepository;
    private final InventoryHistoryService inventoryHistoryService;

    public QuanLyKhoController(
            SanPhamChiTietRepository sanPhamChiTietRepository,
            LichSuKhoRepository lichSuKhoRepository,
            SanPhamHoanTraRepository sanPhamHoanTraRepository,
            InventoryHistoryService inventoryHistoryService) {
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.lichSuKhoRepository = lichSuKhoRepository;
        this.sanPhamHoanTraRepository = sanPhamHoanTraRepository;
        this.inventoryHistoryService = inventoryHistoryService;
    }

    @GetMapping
    public String index(
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model) {
        int currentPage = Math.max(page, 0);
        Page<LichSuKho> historyPage = lichSuKhoRepository.findAll(
                PageRequest.of(currentPage, 10, Sort.by(Sort.Direction.DESC, "ngayTao")));
        model.addAttribute("histories", historyPage.getContent());
        model.addAttribute("historyPage", historyPage);
        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findAllByOrderByIdDesc();
        model.addAttribute("variants", variants);
        model.addAttribute("inventoryProducts", variants.stream()
                .filter(variant -> variant.getSanPham() != null && variant.getSanPham().getId() != null)
                .collect(Collectors.toMap(variant -> variant.getSanPham().getId(), SanPhamChiTiet::getSanPham,
                        (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("inventoryStyles", variants.stream()
                .filter(variant -> variant.getKieuDang() != null && variant.getKieuDang().getId() != null)
                .collect(Collectors.toMap(variant -> variant.getKieuDang().getId(), SanPhamChiTiet::getKieuDang,
                        (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("inventoryColors", variants.stream()
                .filter(variant -> variant.getMauSac() != null && variant.getMauSac().getId() != null)
                .collect(Collectors.toMap(variant -> variant.getMauSac().getId(), SanPhamChiTiet::getMauSac,
                        (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("inventorySizes", variants.stream()
                .filter(variant -> variant.getKichThuoc() != null && variant.getKichThuoc().getId() != null)
                .collect(Collectors.toMap(variant -> variant.getKichThuoc().getId(), SanPhamChiTiet::getKichThuoc,
                        (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("inventoryMaterials", variants.stream()
                .filter(variant -> variant.getChatLieu() != null && variant.getChatLieu().getId() != null)
                .collect(Collectors.toMap(variant -> variant.getChatLieu().getId(), SanPhamChiTiet::getChatLieu,
                        (first, ignored) -> first, LinkedHashMap::new)).values());
        return "admin/quan-ly-kho/index";
    }

    @GetMapping("/hang-loi")
    public String defectiveStock(
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model) {
        Page<SanPhamHoanTra> defectivePage = sanPhamHoanTraRepository.findAllByOrderByIdDesc(
                PageRequest.of(Math.max(page, 0), 10));
        model.addAttribute("items", defectivePage.getContent());
        model.addAttribute("defectivePage", defectivePage);
        model.addAttribute("totalQuantity", sanPhamHoanTraRepository.sumQuantity());
        model.addAttribute("totalVariants", sanPhamHoanTraRepository.countDistinctVariants());
        model.addAttribute("variants", sanPhamChiTietRepository.findAllByOrderByIdDesc().stream()
                .filter(SanPhamChiTiet::isDangHoatDong)
                .toList());
        return "admin/quan-ly-kho/hang-loi";
    }

    @PostMapping("/hang-loi/{id}/hoan-kho")
    @Transactional
    public String returnDefectiveItemToStock(
            @org.springframework.web.bind.annotation.PathVariable Integer id,
            @RequestParam(name = "page", defaultValue = "0") int page,
            RedirectAttributes redirectAttributes) {
        SanPhamHoanTra defectiveItem = sanPhamHoanTraRepository.findById(id).orElse(null);
        if (defectiveItem == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm lỗi cần xử lý.");
            return defectiveStockRedirect(page);
        }

        SanPhamChiTiet variant = defectiveItem.getSanPhamChiTiet();
        int quantity = defectiveItem.getSoLuong() == null ? 0 : defectiveItem.getSoLuong();
        if (variant == null || quantity <= 0) {
            redirectAttributes.addFlashAttribute("error", "Dữ liệu sản phẩm lỗi không hợp lệ.");
            return defectiveStockRedirect(page);
        }

        variant.setSoLuong((variant.getSoLuong() == null ? 0 : variant.getSoLuong()) + quantity);
        sanPhamChiTietRepository.save(variant);
        inventoryHistoryService.record(variant, "HOÀN KHO HÀNG LỖI", quantity);
        sanPhamHoanTraRepository.delete(defectiveItem);
        redirectAttributes.addFlashAttribute("success", "Đã hoàn " + quantity + " sản phẩm về kho bán được.");
        return defectiveStockRedirect(page);
    }

    @PostMapping("/hang-loi/{id}/doi-bien-the")
    @Transactional
    public String changeDefectiveItemVariant(
            @org.springframework.web.bind.annotation.PathVariable Integer id,
            @RequestParam Integer idBienTheMoi,
            @RequestParam(name = "page", defaultValue = "0") int page,
            RedirectAttributes redirectAttributes) {
        SanPhamHoanTra defectiveItem = sanPhamHoanTraRepository.findById(id).orElse(null);
        SanPhamChiTiet targetVariant = sanPhamChiTietRepository.findById(idBienTheMoi).orElse(null);
        if (defectiveItem == null || targetVariant == null || !targetVariant.isDangHoatDong()) {
            redirectAttributes.addFlashAttribute("error", "Biến thể được chọn không hợp lệ hoặc đã ngừng hoạt động.");
            return defectiveStockRedirect(page);
        }

        int quantity = defectiveItem.getSoLuong() == null ? 0 : defectiveItem.getSoLuong();
        if (quantity <= 0) {
            redirectAttributes.addFlashAttribute("error", "Số lượng sản phẩm lỗi không hợp lệ.");
            return defectiveStockRedirect(page);
        }

        targetVariant.setSoLuong((targetVariant.getSoLuong() == null ? 0 : targetVariant.getSoLuong()) + quantity);
        sanPhamChiTietRepository.save(targetVariant);
        inventoryHistoryService.record(targetVariant, "ĐỔI BIẾN THỂ TỪ HÀNG LỖI", quantity);
        sanPhamHoanTraRepository.delete(defectiveItem);
        redirectAttributes.addFlashAttribute("success", "Đã đổi sang biến thể đúng và hoàn " + quantity + " sản phẩm về kho.");
        return defectiveStockRedirect(page);
    }

    @PostMapping("/hang-loi/{id}/huy")
    @Transactional
    public String discardDefectiveItem(
            @org.springframework.web.bind.annotation.PathVariable Integer id,
            @RequestParam(name = "page", defaultValue = "0") int page,
            RedirectAttributes redirectAttributes) {
        SanPhamHoanTra defectiveItem = sanPhamHoanTraRepository.findById(id).orElse(null);
        if (defectiveItem == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm lỗi cần hủy.");
            return defectiveStockRedirect(page);
        }

        SanPhamChiTiet variant = defectiveItem.getSanPhamChiTiet();
        int quantity = defectiveItem.getSoLuong() == null ? 0 : defectiveItem.getSoLuong();
        if (variant != null && quantity > 0) {
            inventoryHistoryService.record(variant, "HỦY HÀNG LỖI", -quantity);
        }
        sanPhamHoanTraRepository.delete(defectiveItem);
        redirectAttributes.addFlashAttribute("success", "Đã hủy sản phẩm khỏi kho xử lý hàng lỗi.");
        return defectiveStockRedirect(page);
    }

    @PostMapping("/nhap")
    public String importStock(
            @RequestParam Integer idSanPhamChiTiet,
            @RequestParam Integer soLuong,
            RedirectAttributes redirectAttributes) {
        if (soLuong == null || soLuong <= 0) {
            redirectAttributes.addFlashAttribute("error", "Số lượng nhập kho phải lớn hơn 0.");
            return "redirect:/admin/quan-ly-kho";
        }
        SanPhamChiTiet variant = sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
        if (variant == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy biến thể sản phẩm.");
            return "redirect:/admin/quan-ly-kho";
        }
        int currentStock = variant.getSoLuong() == null ? 0 : variant.getSoLuong();
        variant.setSoLuong(currentStock + soLuong);
        sanPhamChiTietRepository.save(variant);
        inventoryHistoryService.record(variant, "NHẬP KHO", soLuong);
        redirectAttributes.addFlashAttribute("success", "Đã nhập kho thành công.");
        return "redirect:/admin/quan-ly-kho";
    }

    private String defectiveStockRedirect(int page) {
        return "redirect:/admin/quan-ly-kho/hang-loi?page=" + Math.max(page, 0);
    }
}
