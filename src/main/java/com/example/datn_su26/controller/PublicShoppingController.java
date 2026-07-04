package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.SanPhamCardView;
import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicShoppingController {

    private static final String CUSTOMER_ROLE = "KHACH_HANG";

    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final SanPhamRepository sanPhamRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final DanhMucRepository danhMucRepository;

    public PublicShoppingController(
            SanPhamChiTietRepository sanPhamChiTietRepository,
            SanPhamRepository sanPhamRepository,
            HinhAnhSanPhamRepository hinhAnhSanPhamRepository,
            DanhMucRepository danhMucRepository) {
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.hinhAnhSanPhamRepository = hinhAnhSanPhamRepository;
        this.danhMucRepository = danhMucRepository;
    }

    @ModelAttribute("clientKey")
    public String clientKey(HttpServletRequest request) {
        return ShoppingClientContext.resolveOrCreateClientKey(request);
    }

    @GetMapping("/mua-hang/san-pham")
    public String publicShop(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<SanPham> products = StringUtils.hasText(trimmedKeyword)
                ? sanPhamRepository.searchActiveForStorefront(trimmedKeyword)
                : sanPhamRepository.findActiveForStorefront();
        List<SanPhamChiTiet> variants = StringUtils.hasText(trimmedKeyword)
                ? sanPhamChiTietRepository.searchActiveForSale(trimmedKeyword)
                : sanPhamChiTietRepository.findActiveForSale();
        List<SanPhamCardView> productCards = buildProductCards(products, variants);

        model.addAttribute("productCards", productCards);
        model.addAttribute("productImages", buildProductImages(productCards));
        model.addAttribute("categories", activeCategories());
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("loggedInCustomer", isCustomer(userDetails));
        return "khach-hang/public-shop";
    }

    @GetMapping("/mua-hang/san-pham/{id}")
    public String productDetail(
            @PathVariable Integer id,
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .filter(SanPham::isDangHoatDong)
                .orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Sản phẩm không tồn tại hoặc đã ngừng bán.");
            return "redirect:/mua-hang/san-pham";
        }

        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findActiveForSale().stream()
                .filter(variant -> variant.getSanPham() != null && id.equals(variant.getSanPham().getId()))
                .toList();
        List<String> images = hinhAnhSanPhamRepository.findBySanPhamOrderByIdDesc(sanPham).stream()
                .filter(HinhAnhSanPham::isDangHoatDong)
                .map(HinhAnhSanPham::getUrl)
                .filter(StringUtils::hasText)
                .toList();

        model.addAttribute("sanPham", sanPham);
        model.addAttribute("variants", variants);
        model.addAttribute("images", images);
        BigDecimal priceFrom = priceBound(variants, true);
        model.addAttribute("priceFrom", priceFrom == null ? sanPham.getGiaGoc() : priceFrom);
        model.addAttribute("priceTo", priceBound(variants, false));
        model.addAttribute("totalStock", totalStock(variants));
        model.addAttribute("loggedInCustomer", isCustomer(userDetails));
        return "khach-hang/product-detail";
    }

    private boolean isCustomer(SneakerUserDetails userDetails) {
        return userDetails != null && CUSTOMER_ROLE.equals(userDetails.getRoleCode());
    }

    /**
     * Build one storefront card per active product, then attach the cheapest
     * in-stock variant when one exists so products without variants still appear.
     */
    private List<SanPhamCardView> buildProductCards(List<SanPham> products, List<SanPhamChiTiet> variants) {
        Map<Integer, SanPhamCardView> byProduct = new LinkedHashMap<>();
        for (SanPham product : products) {
            if (!isVisibleProduct(product)) {
                continue;
            }
            byProduct.put(product.getId(), new SanPhamCardView(product, null, product.getGiaGoc()));
        }

        for (SanPhamChiTiet variant : variants) {
            SanPham product = variant.getSanPham();
            if (!isVisibleProduct(product)) {
                continue;
            }
            Integer productId = product.getId();
            SanPhamCardView current = byProduct.get(productId);
            SanPhamChiTiet currentVariant = current == null ? null : current.getSanPhamChiTiet();
            if (current == null || currentVariant == null || isCheaper(variant, currentVariant)) {
                byProduct.put(productId, new SanPhamCardView(product, variant, variant.getGiaBan()));
            }
        }
        return new ArrayList<>(byProduct.values());
    }

    private boolean isVisibleProduct(SanPham product) {
        return product != null
                && product.getId() != null
                && product.isDangHoatDong()
                && (product.getDanhMuc() == null || product.getDanhMuc().isDangHoatDong());
    }

    private boolean isCheaper(SanPhamChiTiet candidate, SanPhamChiTiet current) {
        if (candidate.getGiaBan() == null) {
            return false;
        }
        return current.getGiaBan() == null || candidate.getGiaBan().compareTo(current.getGiaBan()) < 0;
    }

    private BigDecimal priceBound(List<SanPhamChiTiet> variants, boolean min) {
        return variants.stream()
                .map(SanPhamChiTiet::getGiaBan)
                .filter(Objects::nonNull)
                .reduce((a, b) -> {
                    int cmp = a.compareTo(b);
                    return (min ? cmp <= 0 : cmp >= 0) ? a : b;
                })
                .orElse(null);
    }

    private int totalStock(List<SanPhamChiTiet> variants) {
        return variants.stream()
                .map(SanPhamChiTiet::getSoLuong)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }

    private List<DanhMuc> activeCategories() {
        return danhMucRepository.findAllByOrderByIdDesc().stream()
                .filter(danhMuc -> Boolean.TRUE.equals(danhMuc.getTrangThai()))
                .toList();
    }

    private Map<Integer, String> buildProductImages(List<SanPhamCardView> products) {
        Map<Integer, String> productImages = new java.util.HashMap<>();
        for (SanPhamCardView card : products) {
            SanPham sanPham = card.getSanPham();
            if (sanPham == null || sanPham.getId() == null || productImages.containsKey(sanPham.getId())) {
                continue;
            }

            hinhAnhSanPhamRepository.findBySanPhamOrderByIdDesc(sanPham).stream()
                    .filter(HinhAnhSanPham::isDangHoatDong)
                    .findFirst()
                    .map(HinhAnhSanPham::getUrl)
                    .ifPresent(url -> productImages.put(sanPham.getId(), url));
        }
        return productImages;
    }
}
