package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.SanPhamCardView;
import com.example.datn_su26.dto.ProductPromotionPreview;
import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.service.DotGiamGiaPricingService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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
    private static final int PRODUCT_PAGE_SIZE = 12;

    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final SanPhamRepository sanPhamRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final DanhMucRepository danhMucRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final DotGiamGiaPricingService dotGiamGiaPricingService;

    public PublicShoppingController(
            SanPhamChiTietRepository sanPhamChiTietRepository,
            SanPhamRepository sanPhamRepository,
            HinhAnhSanPhamRepository hinhAnhSanPhamRepository,
            DanhMucRepository danhMucRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            DotGiamGiaPricingService dotGiamGiaPricingService) {
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.hinhAnhSanPhamRepository = hinhAnhSanPhamRepository;
        this.danhMucRepository = danhMucRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.dotGiamGiaPricingService = dotGiamGiaPricingService;
    }

    @ModelAttribute("clientKey")
    public String clientKey(HttpServletRequest request) {
        return ShoppingClientContext.resolveOrCreateClientKey(request);
    }

    @GetMapping("/mua-hang/san-pham")
    public String publicShop(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "idDanhMuc", required = false) Integer idDanhMuc,
            @RequestParam(name = "idKichThuoc", required = false) Integer idKichThuoc,
            @RequestParam(name = "idMauSac", required = false) Integer idMauSac,
            @RequestParam(name = "idKieuDang", required = false) Integer idKieuDang,
            @RequestParam(name = "idChatLieu", required = false) Integer idChatLieu,
            @RequestParam(name = "giaTu", required = false) BigDecimal giaTu,
            @RequestParam(name = "giaDen", required = false) BigDecimal giaDen,
            @RequestParam(name = "sapXep", required = false) String sapXep,
            @RequestParam(name = "page", defaultValue = "1") int page,
            HttpServletRequest request,
            Model model) {
        if (isCustomer(userDetails)) {
            return "redirect:/khach-hang?clientKey="
                    + ShoppingClientContext.resolveOrCreateClientKey(request);
        }

        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<SanPham> products = StringUtils.hasText(trimmedKeyword)
                ? sanPhamRepository.searchActiveForStorefront(trimmedKeyword)
                : sanPhamRepository.findActiveForStorefront();
        List<SanPhamChiTiet> variants = StringUtils.hasText(trimmedKeyword)
                ? sanPhamChiTietRepository.searchActiveForSale(trimmedKeyword)
                : sanPhamChiTietRepository.findActiveForSale();
        List<SanPhamChiTiet> allVariants = variants;
        variants = variants.stream()
                .filter(variant -> idDanhMuc == null || (variant.getSanPham() != null
                        && variant.getSanPham().getDanhMuc() != null
                        && idDanhMuc.equals(variant.getSanPham().getDanhMuc().getId())))
                .filter(variant -> idKichThuoc == null || (variant.getKichThuoc() != null && idKichThuoc.equals(variant.getKichThuoc().getId())))
                .filter(variant -> idMauSac == null || (variant.getMauSac() != null && idMauSac.equals(variant.getMauSac().getId())))
                .filter(variant -> idKieuDang == null || (variant.getKieuDang() != null
                        && idKieuDang.equals(variant.getKieuDang().getId())))
                .filter(variant -> idChatLieu == null || (variant.getChatLieu() != null
                        && idChatLieu.equals(variant.getChatLieu().getId())))
                .filter(variant -> giaTu == null || (variant.getGiaBan() != null && variant.getGiaBan().compareTo(giaTu) >= 0))
                .filter(variant -> giaDen == null || (variant.getGiaBan() != null && variant.getGiaBan().compareTo(giaDen) <= 0))
                .toList();
        var matchingProductIds = variants.stream()
                .map(variant -> variant.getSanPham() == null ? null : variant.getSanPham().getId())
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        products = products.stream().filter(product -> matchingProductIds.contains(product.getId())).toList();
        List<SanPhamCardView> productCards = buildProductCards(products, variants);
        Comparator<SanPhamCardView> byPrice = Comparator.comparing(
                SanPhamCardView::getGiaBan, Comparator.nullsLast(Comparator.naturalOrder()));
        if ("GIA_TANG".equals(sapXep)) {
            productCards.sort(byPrice);
        } else if ("GIA_GIAM".equals(sapXep)) {
            productCards.sort(byPrice.reversed());
        } else if ("MOI_NHAT".equals(sapXep)) {
            productCards.sort(Comparator.comparing(card -> card.getSanPham().getId(), Comparator.reverseOrder()));
        }
        int productTotalItems = productCards.size();
        int productTotalPages = Math.max(1, (productTotalItems + PRODUCT_PAGE_SIZE - 1) / PRODUCT_PAGE_SIZE);
        int productCurrentPage = Math.min(Math.max(page, 1), productTotalPages);
        int productFromIndex = Math.min((productCurrentPage - 1) * PRODUCT_PAGE_SIZE, productTotalItems);
        int productToIndex = Math.min(productFromIndex + PRODUCT_PAGE_SIZE, productTotalItems);
        List<SanPhamCardView> pagedProductCards = productCards.subList(productFromIndex, productToIndex);

        model.addAttribute("productCards", pagedProductCards);
        model.addAttribute("productImages", buildProductImages(pagedProductCards));
        model.addAttribute("campaignPromotionBadges", buildCampaignPromotionBadges(pagedProductCards));
        model.addAttribute("productDiscountBadges", buildProductDiscountBadges(allVariants));
        model.addAttribute("productPromotionPreviews", buildProductPromotionPreviews(allVariants));
        model.addAttribute("categories", activeCategories());
        model.addAttribute("filterSizes", allVariants.stream().filter(variant -> variant.getKichThuoc() != null)
                .collect(java.util.stream.Collectors.toMap(variant -> variant.getKichThuoc().getId(),
                        SanPhamChiTiet::getKichThuoc, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("filterColors", allVariants.stream().filter(variant -> variant.getMauSac() != null)
                .collect(java.util.stream.Collectors.toMap(variant -> variant.getMauSac().getId(),
                        SanPhamChiTiet::getMauSac, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("filterStyles", allVariants.stream().filter(variant -> variant.getKieuDang() != null)
                .collect(java.util.stream.Collectors.toMap(variant -> variant.getKieuDang().getId(),
                        SanPhamChiTiet::getKieuDang, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("filterMaterials", allVariants.stream()
                .map(SanPhamChiTiet::getChatLieu)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toMap(material -> material.getId(), material -> material,
                        (first, ignored) -> first, LinkedHashMap::new))
                .values());
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("idDanhMuc", idDanhMuc);
        model.addAttribute("idKichThuoc", idKichThuoc);
        model.addAttribute("idMauSac", idMauSac);
        model.addAttribute("idKieuDang", idKieuDang);
        model.addAttribute("idChatLieu", idChatLieu);
        model.addAttribute("giaTu", giaTu);
        model.addAttribute("giaDen", giaDen);
        model.addAttribute("sapXep", sapXep);
        model.addAttribute("productCurrentPage", productCurrentPage);
        model.addAttribute("productTotalPages", productTotalPages);
        model.addAttribute("productTotalItems", productTotalItems);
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

        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findActiveForSelection().stream()
                .filter(variant -> variant.getSanPham() != null && id.equals(variant.getSanPham().getId()))
                .toList();
        List<String> images = hinhAnhSanPhamRepository.findBySanPhamOrderByIdDesc(sanPham).stream()
                .filter(HinhAnhSanPham::isDangHoatDong)
                .map(HinhAnhSanPham::getUrl)
                .filter(StringUtils::hasText)
                .toList();

        model.addAttribute("sanPham", sanPham);
        model.addAttribute("variants", variants);
        model.addAttribute("variantDiscountNotices", activeDiscountNotices(variants));
        model.addAttribute("styleOptions", variants.stream()
                .filter(variant -> variant.getKieuDang() != null)
                .collect(java.util.stream.Collectors.toMap(variant -> variant.getKieuDang().getId(),
                        SanPhamChiTiet::getKieuDang, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("colorOptions", variants.stream()
                .filter(variant -> variant.getMauSac() != null)
                .collect(java.util.stream.Collectors.toMap(variant -> variant.getMauSac().getId(),
                        SanPhamChiTiet::getMauSac, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("sizeOptions", variants.stream()
                .filter(variant -> variant.getKichThuoc() != null)
                .collect(java.util.stream.Collectors.toMap(variant -> variant.getKichThuoc().getId(),
                        SanPhamChiTiet::getKichThuoc, (first, ignored) -> first, LinkedHashMap::new)).values());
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

    private List<VariantDiscountNotice> activeDiscountNotices(List<SanPhamChiTiet> variants) {
        LocalDateTime now = LocalDateTime.now();
        List<VariantDiscountNotice> notices = maGiamGiaRepository.findAll().stream()
                .filter(discount -> discount.isGiamGiaSanPham() && isDiscountAvailable(discount, now))
                .flatMap(discount -> variants.stream()
                        .filter(variant -> appliesToVariant(discount, variant))
                        .map(variant -> new VariantDiscountNotice(
                                variant.getId(),
                                discountMessage(discount),
                                discount.getKieuGiamGia(),
                                discount.getGiaTriGiam(),
                                discount.getGiaTriGiamToiDa(),
                                discount.getGiaTriToiThieu())))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        variants.stream()
                .filter(variant -> variant.getGiaBan() != null)
                .forEach(variant -> dotGiamGiaPricingService.findBestCampaign(variant, variant.getGiaBan())
                        .ifPresent(campaign -> notices.add(new VariantDiscountNotice(
                                variant.getId(),
                                "Đợt " + campaign.getTenDot() + ": " + campaign.getGiaTriHienThi() + ".",
                                campaign.getKieuGiamGia(), campaign.getGiaTriGiam(), null, BigDecimal.ZERO))));
        return notices;
    }

    private Map<Integer, String> buildProductDiscountBadges(List<SanPhamChiTiet> variants) {
        Map<Integer, SanPhamChiTiet> variantsById = variants.stream()
                .filter(variant -> variant.getId() != null)
                .collect(java.util.stream.Collectors.toMap(
                        SanPhamChiTiet::getId, variant -> variant, (first, ignored) -> first));
        Map<Integer, String> badgesByProductId = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        for (MaGiamGia discount : maGiamGiaRepository.findAll()) {
            if (!discount.isGiamGiaSanPham() || !isDiscountAvailable(discount, now)) {
                continue;
            }
            String badge = formatDiscountBadge(discount);
            for (SanPhamChiTiet eligibleVariant : discount.getSanPhamChiTiets()) {
                SanPhamChiTiet variant = eligibleVariant == null || eligibleVariant.getId() == null
                        ? null : variantsById.get(eligibleVariant.getId());
                if (variant != null && variant.getSanPham() != null && variant.getSanPham().getId() != null) {
                    badgesByProductId.putIfAbsent(variant.getSanPham().getId(), badge);
                }
            }
        }
        return badgesByProductId;
    }

    private Map<Integer, ProductPromotionPreview> buildProductPromotionPreviews(List<SanPhamChiTiet> variants) {
        Map<Integer, ProductPromotionPreview> previews = new LinkedHashMap<>();
        List<MaGiamGia> discounts = maGiamGiaRepository.findAll().stream()
                .filter(MaGiamGia::isGiamGiaSanPham)
                .filter(discount -> isDiscountAvailable(discount, LocalDateTime.now()))
                .toList();
        for (SanPhamChiTiet variant : variants) {
            if (variant == null || variant.getSanPham() == null || variant.getSanPham().getId() == null
                    || variant.getGiaBan() == null || !isLowTopVariant(variant)) {
                continue;
            }
            MaGiamGia bestDiscount = discounts.stream()
                    .filter(discount -> appliesToVariant(discount, variant))
                    .max(Comparator.comparing(discount -> calculateProductUnitDiscount(discount, variant.getGiaBan())))
                    .orElse(null);
            if (bestDiscount == null) {
                continue;
            }
            BigDecimal amount = calculateProductUnitDiscount(bestDiscount, variant.getGiaBan());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            ProductPromotionPreview candidate = new ProductPromotionPreview(
                    variant.getGiaBan(), variant.getGiaBan().subtract(amount), formatDiscountBadge(bestDiscount));
            previews.merge(variant.getSanPham().getId(), candidate,
                    (current, next) -> next.getGiaSauGiam().compareTo(current.getGiaSauGiam()) < 0 ? next : current);
        }
        return previews;
    }

    private boolean isLowTopVariant(SanPhamChiTiet variant) {
        return variant.getKieuDang() != null
                && "Cổ thấp".equalsIgnoreCase(variant.getKieuDang().getTenKieuDang());
    }

    private String formatDiscountBadge(MaGiamGia discount) {
        if ("PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())) {
            return "-" + discount.getGiaTriGiam().stripTrailingZeros().toPlainString() + "%";
        }
        return "-" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
                .format(discount.getGiaTriGiam()) + " đ";
    }

    private boolean isDiscountAvailable(MaGiamGia discount, LocalDateTime now) {
        return discount != null
                && discount.isDangHoatDong()
                && !discount.isHetLuot()
                && discount.getGiaTriGiam() != null
                && (discount.getNgayBatDau() == null || !discount.getNgayBatDau().isAfter(now))
                && (discount.getNgayKetThuc() == null || discount.getNgayKetThuc().isAfter(now));
    }

    private boolean appliesToVariant(MaGiamGia discount, SanPhamChiTiet variant) {
        return variant != null && variant.getId() != null
                && !discount.getSanPhamChiTiets().isEmpty()
                && discount.getSanPhamChiTiets().stream()
                .anyMatch(eligible -> variant.getId().equals(eligible.getId()));
    }

    private String discountMessage(MaGiamGia discount) {
        String value = "PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())
                ? "giảm " + discount.getGiaTriGiam().stripTrailingZeros().toPlainString() + "%"
                : "giảm " + discount.getGiaTriGiam().stripTrailingZeros().toPlainString() + " đ";
        if (discount.getGiaTriGiamToiDa() != null && "PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())) {
            value += ", tối đa " + discount.getGiaTriGiamToiDa().stripTrailingZeros().toPlainString() + " đ";
        }
        if (discount.getGiaTriToiThieu() != null) {
            value += " cho đơn từ " + discount.getGiaTriToiThieu().stripTrailingZeros().toPlainString() + " đ";
        }
        return "Mã " + discount.getMaCode() + ": " + value + ".";
    }

    private record VariantDiscountNotice(
            Integer variantId,
            String message,
            String discountType,
            BigDecimal discountValue,
            BigDecimal maximumDiscount,
            BigDecimal minimumSubtotal) {
    }

    /**
     * Build one storefront card per active product, then attach the cheapest
     * in-stock variant when one exists so products without variants still appear.
     */
    private List<SanPhamCardView> buildProductCards(List<SanPham> products, List<SanPhamChiTiet> variants) {
        Map<Integer, SanPhamCardView> byProduct = new LinkedHashMap<>();
        List<MaGiamGia> activeProductDiscounts = maGiamGiaRepository.findAll().stream()
                .filter(MaGiamGia::isGiamGiaSanPham)
                .filter(discount -> isDiscountAvailable(discount, LocalDateTime.now()))
                .toList();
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
            BigDecimal discountedPrice = calculateCardPriceAfterProductDiscount(variant, activeProductDiscounts);
            if (current == null || currentVariant == null || isCheaper(discountedPrice, current.getGiaBan())) {
                byProduct.put(productId, new SanPhamCardView(product, variant, discountedPrice, variant.getGiaBan()));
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

    private boolean isCheaper(BigDecimal candidate, BigDecimal current) {
        if (candidate == null) {
            return false;
        }
        return current == null || candidate.compareTo(current) < 0;
    }

    private BigDecimal calculateCardPriceAfterProductDiscount(SanPhamChiTiet variant,
                                                                List<MaGiamGia> discounts) {
        if (variant == null || variant.getGiaBan() == null) {
            return null;
        }
        BigDecimal greatestDiscount = discounts.stream()
                .filter(discount -> appliesToVariant(discount, variant))
                .map(discount -> calculateProductUnitDiscount(discount, variant.getGiaBan()))
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        greatestDiscount = greatestDiscount.max(
                dotGiamGiaPricingService.calculateBestUnitDiscount(variant, variant.getGiaBan()));
        return variant.getGiaBan().subtract(greatestDiscount).max(BigDecimal.ZERO);
    }

    private Map<Integer, String> buildCampaignPromotionBadges(List<SanPhamCardView> productCards) {
        Map<Integer, String> badges = new LinkedHashMap<>();
        for (SanPhamCardView card : productCards) {
            SanPhamChiTiet variant = card.getSanPhamChiTiet();
            if (card.getSanPham() == null || card.getSanPham().getId() == null
                    || variant == null || variant.getGiaBan() == null || card.getGiaBan() == null) {
                continue;
            }
            BigDecimal campaignPrice = dotGiamGiaPricingService.calculateDiscountedPrice(variant, variant.getGiaBan());
            if (campaignPrice != null && campaignPrice.compareTo(variant.getGiaBan()) < 0
                    && card.getGiaBan().compareTo(campaignPrice) == 0) {
                badges.put(card.getSanPham().getId(), "Đang giảm theo đợt");
            }
        }
        return badges;
    }

    private BigDecimal calculateProductUnitDiscount(MaGiamGia discount, BigDecimal unitPrice) {
        if (discount == null || unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = "PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())
                ? unitPrice.multiply(discount.getGiaTriGiam()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
                : discount.getGiaTriGiam();
        if ("PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())
                && discount.getGiaTriGiamToiDa() != null
                && discount.getGiaTriGiamToiDa().compareTo(BigDecimal.ZERO) > 0) {
            amount = amount.min(discount.getGiaTriGiamToiDa());
        }
        return amount.min(unitPrice).max(BigDecimal.ZERO);
    }

    private BigDecimal priceBound(List<SanPhamChiTiet> variants, boolean min) {
        return variants.stream()
                .map(variant -> dotGiamGiaPricingService.calculateDiscountedPrice(variant, variant.getGiaBan()))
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
