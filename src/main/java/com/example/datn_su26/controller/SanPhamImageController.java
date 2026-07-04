package com.example.datn_su26.controller;

import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.service.ProductImageStorageService;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/san-pham/{idSanPham}/anh")
public class SanPhamImageController {

    private final SanPhamRepository sanPhamRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final ProductImageStorageService productImageStorageService;

    public SanPhamImageController(
            SanPhamRepository sanPhamRepository,
            HinhAnhSanPhamRepository hinhAnhSanPhamRepository,
            ProductImageStorageService productImageStorageService) {
        this.sanPhamRepository = sanPhamRepository;
        this.hinhAnhSanPhamRepository = hinhAnhSanPhamRepository;
        this.productImageStorageService = productImageStorageService;
    }

    @GetMapping
    public String index(
            @PathVariable Integer idSanPham,
            Model model,
            RedirectAttributes redirectAttributes) {
        SanPham sanPham = findSanPham(idSanPham);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/admin/san-pham";
        }

        model.addAttribute("sanPham", sanPham);
        model.addAttribute("images", hinhAnhSanPhamRepository.findBySanPhamOrderByIdDesc(sanPham));
        return "admin/san-pham/anh";
    }

    @PostMapping
    public String upload(
            @PathVariable Integer idSanPham,
            @RequestParam("files") MultipartFile[] files,
            RedirectAttributes redirectAttributes) {
        SanPham sanPham = findSanPham(idSanPham);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/admin/san-pham";
        }

        List<MultipartFile> selectedFiles = files == null
                ? List.of()
                : Arrays.stream(files).filter(file -> file != null && !file.isEmpty()).toList();
        if (selectedFiles.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn ảnh để upload.");
            return "redirect:/admin/san-pham/" + idSanPham + "/anh";
        }

        try {
            for (MultipartFile file : selectedFiles) {
                String url = productImageStorageService.store(file);
                HinhAnhSanPham image = new HinhAnhSanPham();
                image.setSanPham(sanPham);
                image.setUrl(url);
                image.setTrangThai(true);
                hinhAnhSanPhamRepository.save(image);
            }
            redirectAttributes.addFlashAttribute("success", "Upload ảnh sản phẩm thành công.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }

        return "redirect:/admin/san-pham/" + idSanPham + "/anh";
    }

    @PostMapping("/{idAnh}/sua")
    public String update(
            @PathVariable Integer idSanPham,
            @PathVariable Integer idAnh,
            @RequestParam(name = "file", required = false) MultipartFile file,
            @RequestParam(name = "trangThai", defaultValue = "false") Boolean trangThai,
            RedirectAttributes redirectAttributes) {
        SanPham sanPham = findSanPham(idSanPham);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/admin/san-pham";
        }

        HinhAnhSanPham image = findImage(sanPham, idAnh);
        if (image == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy ảnh sản phẩm.");
            return "redirect:/admin/san-pham/" + idSanPham + "/anh";
        }

        try {
            String oldUrl = image.getUrl();
            boolean hasNewFile = file != null && !file.isEmpty();
            if (hasNewFile) {
                image.setUrl(productImageStorageService.store(file));
            }
            image.setTrangThai(Boolean.TRUE.equals(trangThai));
            hinhAnhSanPhamRepository.save(image);

            if (hasNewFile) {
                productImageStorageService.delete(oldUrl);
            }
            redirectAttributes.addFlashAttribute("success", "Cập nhật ảnh sản phẩm thành công.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }

        return "redirect:/admin/san-pham/" + idSanPham + "/anh";
    }

    @PostMapping("/{idAnh}/xoa")
    public String delete(
            @PathVariable Integer idSanPham,
            @PathVariable Integer idAnh,
            RedirectAttributes redirectAttributes) {
        SanPham sanPham = findSanPham(idSanPham);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/admin/san-pham";
        }

        HinhAnhSanPham image = findImage(sanPham, idAnh);
        if (image == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy ảnh sản phẩm.");
            return "redirect:/admin/san-pham/" + idSanPham + "/anh";
        }

        try {
            String url = image.getUrl();
            hinhAnhSanPhamRepository.delete(image);
            productImageStorageService.delete(url);
            redirectAttributes.addFlashAttribute("success", "Xóa ảnh sản phẩm thành công.");
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }

        return "redirect:/admin/san-pham/" + idSanPham + "/anh";
    }

    private SanPham findSanPham(Integer idSanPham) {
        return sanPhamRepository.findById(idSanPham).orElse(null);
    }

    private HinhAnhSanPham findImage(SanPham sanPham, Integer idAnh) {
        return hinhAnhSanPhamRepository.findByIdAndSanPham(idAnh, sanPham).orElse(null);
    }
}
