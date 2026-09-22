package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.config.CustomerWalletSchemaInitializer;
import com.example.datn_su26.config.GuestCheckoutSchemaInitializer;
import com.example.datn_su26.config.PaymentSchemaInitializer;
import com.example.datn_su26.config.ShippingSchemaInitializer;
import com.example.datn_su26.dto.SanPhamCardView;
import com.example.datn_su26.dto.ProductPromotionPreview;
import com.example.datn_su26.dto.ShippingCalculationRequest;
import com.example.datn_su26.dto.ShippingCalculationResponse;
import com.example.datn_su26.entity.DiaChiVanChuyen;
import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.NapTien;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.Tinh;
import com.example.datn_su26.entity.Xa;
import com.example.datn_su26.entity.YeuCauTraHang;
import com.example.datn_su26.repository.DiaChiVanChuyenRepository;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.GioHangRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.HuyenRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.NapTienRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.repository.TinhRepository;
import com.example.datn_su26.repository.XaRepository;
import com.example.datn_su26.repository.YeuCauTraHangRepository;
import com.example.datn_su26.service.DiscountSelectionService;
import com.example.datn_su26.service.DotGiamGiaPricingService;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.HoaDonTotalService;
import com.example.datn_su26.service.OrderStatusEmailService;
import com.example.datn_su26.service.ShippingFeeService;
import com.example.datn_su26.service.ShippingCalculationService;
import com.example.datn_su26.service.ThongBaoService;
import com.example.datn_su26.util.ThanhToanOptions;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/khach-hang")
public class KhachHangMuaHangController {

    private static final int PRODUCT_PAGE_SIZE = 12;

    private static final String CUSTOMER_ROLE = "KHACH_HANG";
    private static final String ACTIVE_CART = "DANG_SU_DUNG";
    private static final String ORDERED_CART = "DA_DAT_HANG";
    private static final String INVOICE_WAITING = "CHO_XAC_NHAN";
    private static final String INVOICE_CONFIRMED = "DA_XAC_NHAN";
    private static final String INVOICE_SHIPPING = "DANG_GIAO";
    private static final String INVOICE_COMPLETED = "HOAN_THANH";
    private static final String GUEST_DISCOUNT_LOGIN_MESSAGE =
            "Khách vãng lai cần đăng nhập để áp dụng mã giảm giá.";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    // Vietnamese mobile number in local format: starts with 0 and has exactly 10 digits.
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0[0-9]{9}$");
    private static final String PRODUCT_DISCOUNT_UNAVAILABLE_MESSAGE =
            "Mã giảm giá sản phẩm đã hết hạn hoặc hết lượt sử dụng. Vui lòng cập nhật giỏ hàng.";
    private static final String PRODUCT_DISCOUNT_CHANGED_MESSAGE =
            "Giá sản phẩm đã thay đổi do mã giảm giá được cập nhật. Vui lòng cập nhật giỏ hàng trước khi đặt hàng.";
    private static final BigDecimal MIN_WALLET_TOP_UP = BigDecimal.valueOf(1_000);
    private static final BigDecimal MAX_WALLET_TOP_UP = BigDecimal.valueOf(100_000_000);
    private static final BigDecimal DAILY_WALLET_TOP_UP_LIMIT = BigDecimal.valueOf(999_999_999);
    private static final String WALLET_PAYMENT_GATEWAY = "NGAN HANG MB BANK";

    private final NguoiDungRepository nguoiDungRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final SanPhamRepository sanPhamRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final GioHangRepository gioHangRepository;
    private final GioHangChiTietRepository gioHangChiTietRepository;
    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final YeuCauTraHangRepository yeuCauTraHangRepository;
    private final DiaChiVanChuyenRepository diaChiVanChuyenRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final TinhRepository tinhRepository;
    private final HuyenRepository huyenRepository;
    private final XaRepository xaRepository;
    private final NapTienRepository napTienRepository;
    private final HoaDonTotalService hoaDonTotalService;
    private final DiscountSelectionService discountSelectionService;
    private final DotGiamGiaPricingService dotGiamGiaPricingService;
    private final ShippingFeeService shippingFeeService;
    private final ShippingCalculationService shippingCalculationService;
    private final ShippingSchemaInitializer shippingSchemaInitializer;
    private final PaymentSchemaInitializer paymentSchemaInitializer;
    private final GuestCheckoutSchemaInitializer guestCheckoutSchemaInitializer;
    private final CustomerWalletSchemaInitializer customerWalletSchemaInitializer;
    private final HoaDonStatusService hoaDonStatusService;
    private final OrderStatusEmailService orderStatusEmailService;
    private final ThongBaoService thongBaoService;

    public KhachHangMuaHangController(
            NguoiDungRepository nguoiDungRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            SanPhamRepository sanPhamRepository,
            HinhAnhSanPhamRepository hinhAnhSanPhamRepository,
            GioHangRepository gioHangRepository,
            GioHangChiTietRepository gioHangChiTietRepository,
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            YeuCauTraHangRepository yeuCauTraHangRepository,
            DiaChiVanChuyenRepository diaChiVanChuyenRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            TinhRepository tinhRepository,
            HuyenRepository huyenRepository,
            XaRepository xaRepository,
            NapTienRepository napTienRepository,
            HoaDonTotalService hoaDonTotalService,
            DiscountSelectionService discountSelectionService,
            DotGiamGiaPricingService dotGiamGiaPricingService,
            ShippingFeeService shippingFeeService,
            ShippingCalculationService shippingCalculationService,
            ShippingSchemaInitializer shippingSchemaInitializer,
            PaymentSchemaInitializer paymentSchemaInitializer,
            GuestCheckoutSchemaInitializer guestCheckoutSchemaInitializer,
            CustomerWalletSchemaInitializer customerWalletSchemaInitializer,
            HoaDonStatusService hoaDonStatusService,
            OrderStatusEmailService orderStatusEmailService,
            ThongBaoService thongBaoService) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.hinhAnhSanPhamRepository = hinhAnhSanPhamRepository;
        this.gioHangRepository = gioHangRepository;
        this.gioHangChiTietRepository = gioHangChiTietRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.yeuCauTraHangRepository = yeuCauTraHangRepository;
        this.diaChiVanChuyenRepository = diaChiVanChuyenRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.tinhRepository = tinhRepository;
        this.huyenRepository = huyenRepository;
        this.xaRepository = xaRepository;
        this.napTienRepository = napTienRepository;
        this.hoaDonTotalService = hoaDonTotalService;
        this.discountSelectionService = discountSelectionService;
        this.dotGiamGiaPricingService = dotGiamGiaPricingService;
        this.shippingFeeService = shippingFeeService;
        this.shippingCalculationService = shippingCalculationService;
        this.shippingSchemaInitializer = shippingSchemaInitializer;
        this.paymentSchemaInitializer = paymentSchemaInitializer;
        this.guestCheckoutSchemaInitializer = guestCheckoutSchemaInitializer;
        this.customerWalletSchemaInitializer = customerWalletSchemaInitializer;
        this.hoaDonStatusService = hoaDonStatusService;
        this.orderStatusEmailService = orderStatusEmailService;
        this.thongBaoService = thongBaoService;
    }

    @ModelAttribute("clientKey")
    public String clientKey(HttpServletRequest request) {
        return ShoppingClientContext.resolveOrCreateClientKey(request);
    }

    @GetMapping("/nap-tien")
    public String topUpWallet(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request,
            Model model) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        if (customer == null) {
            return redirectToShopping(request, "/mua-hang/dang-nhap");
        }

        addCustomerAttributes(model, userDetails, customer, ShoppingClientContext.resolveOrCreateClientKey(request));
        addWalletAttributes(model, customer);
        return "khach-hang/nap-tien";
    }

    @PostMapping("/nap-tien")
    @Transactional
    public String submitTopUpWallet(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "soTien", required = false) BigDecimal soTien,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        if (customer == null) {
            return redirectToShopping(request, "/mua-hang/dang-nhap");
        }

        String error = validateTopUpAmount(soTien);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToShopping(request, "/khach-hang/nap-tien");
        }

        customerWalletSchemaInitializer.ensureSchema();
        BigDecimal normalizedAmount = soTien.setScale(0, java.math.RoundingMode.DOWN);
        NapTien napTien = new NapTien();
        napTien.setMaDon(generateTopUpCode());
        napTien.setNguoiDung(customer);
        napTien.setSoTien(normalizedAmount);
        napTien.setCongThanhToan(WALLET_PAYMENT_GATEWAY);
        napTien.setTrangThai(NapTien.PENDING);
        NapTien savedNapTien = napTienRepository.save(napTien);
        thongBaoService.notifyAdmins(
                "Yêu cầu nạp tiền mới",
                "Khách hàng "
                        + (customer.getHoTen() != null ? customer.getHoTen() : customer.getEmail())
                        + " vừa tạo yêu cầu nạp "
                        + String.format(Locale.ROOT, "%,.0f VND", savedNapTien.getSoTien())
                        + ".",
                "/admin/nap-tien/" + savedNapTien.getId());
        redirectAttributes.addFlashAttribute(
                "success",
                "Nạp tiền thành công. Số dư hiện tại: "
                        + String.format(Locale.ROOT, "%,.0f", customer.getSoDu())
                        + " đ.");
        redirectAttributes.addFlashAttribute("success", "Đã tạo yêu cầu nạp tiền. Vui lòng thanh toán theo thông tin bên dưới.");
        return redirectToShopping(request, "/khach-hang/nap-tien/" + savedNapTien.getId());
    }

    @GetMapping("/nap-tien/{idNapTien}")
    public String topUpWalletDetail(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idNapTien,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        if (customer == null) {
            return redirectToShopping(request, "/mua-hang/dang-nhap");
        }

        NapTien napTien = napTienRepository.findByIdAndNguoiDung(idNapTien, customer).orElse(null);
        if (napTien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giao dịch nạp tiền của bạn.");
            return redirectToShopping(request, "/khach-hang/nap-tien");
        }

        addCustomerAttributes(model, userDetails, customer, ShoppingClientContext.resolveOrCreateClientKey(request));
        model.addAttribute("napTien", napTien);
        model.addAttribute("walletPaymentGateway", WALLET_PAYMENT_GATEWAY);
        model.addAttribute("walletPaymentAccount", "0344526861");
        model.addAttribute("walletPaymentAccountName", "Gold Goose");
        model.addAttribute("walletTopUpQrUrl", buildTopUpVietQrUrl(napTien));
        return "khach-hang/nap-tien-chi-tiet";
    }

    @PostMapping("/nap-tien/{idNapTien}/huy")
    @Transactional
    public String cancelTopUpWallet(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idNapTien,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        if (customer == null) {
            return redirectToShopping(request, "/mua-hang/dang-nhap");
        }

        NapTien napTien = napTienRepository.findByIdAndNguoiDung(idNapTien, customer).orElse(null);
        if (napTien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giao dịch nạp tiền của bạn.");
            return redirectToShopping(request, "/khach-hang/nap-tien");
        }
        if (!NapTien.PENDING.equals(napTien.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Chỉ có thể hủy yêu cầu nạp tiền chưa thanh toán.");
            return redirectToShopping(request, "/khach-hang/nap-tien/" + idNapTien);
        }

        napTien.setTrangThai(NapTien.CANCELLED);
        napTienRepository.save(napTien);
        redirectAttributes.addFlashAttribute("success", "Đã hủy yêu cầu nạp tiền.");
        return redirectToShopping(request, "/khach-hang/nap-tien");
    }

    @GetMapping
    public String shop(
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
        NguoiDung customer = findCurrentCustomer(userDetails);
        if (customer == null) {
            return "redirect:/mua-hang/san-pham";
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
                .filter(variant -> idKichThuoc == null || (variant.getKichThuoc() != null
                        && idKichThuoc.equals(variant.getKichThuoc().getId())))
                .filter(variant -> idMauSac == null || (variant.getMauSac() != null
                        && idMauSac.equals(variant.getMauSac().getId())))
                .filter(variant -> idKieuDang == null || (variant.getKieuDang() != null
                        && idKieuDang.equals(variant.getKieuDang().getId())))
                .filter(variant -> idChatLieu == null || (variant.getChatLieu() != null
                        && idChatLieu.equals(variant.getChatLieu().getId())))
                .filter(variant -> giaTu == null || (variant.getGiaBan() != null
                        && variant.getGiaBan().compareTo(giaTu) >= 0))
                .filter(variant -> giaDen == null || (variant.getGiaBan() != null
                        && variant.getGiaBan().compareTo(giaDen) <= 0))
                .toList();
        var matchingProductIds = variants.stream()
                .map(variant -> variant.getSanPham() == null ? null : variant.getSanPham().getId())
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        products = products.stream()
                .filter(product -> matchingProductIds.contains(product.getId()))
                .toList();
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

        addCustomerAttributes(model, userDetails, customer, ShoppingClientContext.resolveOrCreateClientKey(request));
        model.addAttribute("products", products);
        model.addAttribute("productCards", pagedProductCards);
        model.addAttribute("productImages", buildProductImages(pagedProductCards));
        model.addAttribute("campaignPromotionBadges", buildCampaignPromotionBadges(pagedProductCards));
        model.addAttribute("productDiscountBadges", buildProductDiscountBadges(allVariants));
        model.addAttribute("productPromotionPreviews", buildProductPromotionPreviews(allVariants));
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("categories", allVariants.stream()
                .map(SanPhamChiTiet::getSanPham)
                .filter(Objects::nonNull)
                .map(SanPham::getDanhMuc)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(danhMuc -> danhMuc.getId(), danhMuc -> danhMuc,
                        (first, ignored) -> first, LinkedHashMap::new))
                .values());
        model.addAttribute("filterSizes", allVariants.stream()
                .filter(variant -> variant.getKichThuoc() != null)
                .collect(Collectors.toMap(variant -> variant.getKichThuoc().getId(),
                        SanPhamChiTiet::getKichThuoc, (first, ignored) -> first, LinkedHashMap::new))
                .values());
        model.addAttribute("filterColors", allVariants.stream()
                .filter(variant -> variant.getMauSac() != null)
                .collect(Collectors.toMap(variant -> variant.getMauSac().getId(),
                        SanPhamChiTiet::getMauSac, (first, ignored) -> first, LinkedHashMap::new))
                .values());
        model.addAttribute("filterStyles", allVariants.stream()
                .filter(variant -> variant.getKieuDang() != null)
                .collect(Collectors.toMap(variant -> variant.getKieuDang().getId(),
                        SanPhamChiTiet::getKieuDang,
                        (first, ignored) -> first, LinkedHashMap::new))
                .values());
        model.addAttribute("filterMaterials", allVariants.stream()
                .map(SanPhamChiTiet::getChatLieu)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(material -> material.getId(), material -> material,
                        (first, ignored) -> first, LinkedHashMap::new))
                .values());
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
        return "khach-hang/dashboard";
    }

    /**
     * Build one storefront card per active product, then attach the cheapest
     * in-stock variant when one exists so products without variants still appear.
     */
    private List<SanPhamCardView> buildProductCards(List<SanPham> products, List<SanPhamChiTiet> variants) {
        Map<Integer, SanPhamCardView> byProduct = new LinkedHashMap<>();
        List<MaGiamGia> activeProductDiscounts = maGiamGiaRepository.findAll().stream()
                .filter(MaGiamGia::isGiamGiaSanPham)
                .filter(discount -> isActiveProductDiscount(discount, LocalDateTime.now()))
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
            boolean cheaper = discountedPrice != null
                    && (currentVariant == null || current.getGiaBan() == null
                            || discountedPrice.compareTo(current.getGiaBan()) < 0);
            if (current == null || currentVariant == null || cheaper) {
                byProduct.put(productId, new SanPhamCardView(product, variant, discountedPrice, variant.getGiaBan()));
            }
        }
        return new ArrayList<>(byProduct.values());
    }

    private BigDecimal calculateCardPriceAfterProductDiscount(SanPhamChiTiet variant,
                                                                List<MaGiamGia> discounts) {
        if (variant == null || variant.getGiaBan() == null) {
            return null;
        }
        BigDecimal greatestDiscount = discounts.stream()
                .filter(discount -> isProductDiscountApplicableToVariant(discount, variant))
                .map(discount -> calculateProductUnitDiscountAmount(discount, variant.getGiaBan()))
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

    private Map<Integer, String> buildProductDiscountBadges(List<SanPhamChiTiet> variants) {
        Map<Integer, SanPhamChiTiet> variantsById = variants.stream()
                .filter(variant -> variant.getId() != null)
                .collect(Collectors.toMap(SanPhamChiTiet::getId, variant -> variant, (first, ignored) -> first));
        Map<Integer, String> badgesByProductId = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        for (MaGiamGia discount : maGiamGiaRepository.findAll()) {
            if (!isActiveProductDiscount(discount, now)) {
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
                .filter(discount -> isActiveProductDiscount(discount, LocalDateTime.now()))
                .toList();
        for (SanPhamChiTiet variant : variants) {
            if (variant == null || variant.getSanPham() == null || variant.getSanPham().getId() == null
                    || variant.getGiaBan() == null || !isLowTopVariant(variant)) {
                continue;
            }
            MaGiamGia bestDiscount = discounts.stream()
                    .filter(discount -> isProductDiscountApplicableToVariant(discount, variant))
                    .max(Comparator.comparing(discount -> calculateProductUnitDiscountAmount(discount, variant.getGiaBan())))
                    .orElse(null);
            if (bestDiscount == null) {
                continue;
            }
            BigDecimal amount = calculateProductUnitDiscountAmount(bestDiscount, variant.getGiaBan());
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

    private boolean isActiveProductDiscount(MaGiamGia discount, LocalDateTime now) {
        return discount != null
                && discount.isGiamGiaSanPham()
                && discount.isDangHoatDong()
                && !discount.isHetLuot()
                && discount.getGiaTriGiam() != null
                && (discount.getNgayBatDau() == null || !discount.getNgayBatDau().isAfter(now))
                && (discount.getNgayKetThuc() == null || discount.getNgayKetThuc().isAfter(now));
    }

    private String formatDiscountBadge(MaGiamGia discount) {
        if ("PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())) {
            return "-" + discount.getGiaTriGiam().stripTrailingZeros().toPlainString() + "%";
        }
        return "-" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
                .format(discount.getGiaTriGiam()) + " đ";
    }

    private boolean isVisibleProduct(SanPham product) {
        return product != null
                && product.getId() != null
                && product.isDangHoatDong()
                && (product.getDanhMuc() == null || product.getDanhMuc().isDangHoatDong());
    }

    @PostMapping("/gio-hang/them")
    @Transactional
    public String addToCart(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "idSanPhamChiTiet", required = false) Integer idSanPhamChiTiet,
            @RequestParam(name = "soLuong", required = false) Integer soLuong,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        SanPhamChiTiet sanPhamChiTiet = findProductDetail(idSanPhamChiTiet);
        GioHang currentCart = findActiveCart(customer, clientKey);
        GioHangChiTiet existingItem = sanPhamChiTiet == null || currentCart == null
                ? null
                : gioHangChiTietRepository.findByGioHangAndSanPhamChiTiet(currentCart, sanPhamChiTiet).orElse(null);
        int currentQuantity = existingItem == null || existingItem.getSoLuong() == null ? 0 : existingItem.getSoLuong();
        Integer requestedQuantity = soLuong == null ? null : currentQuantity + soLuong;
        // Stock can change while the customer is shopping. Keep the selected item in the cart;
        // the final locked stock validation is performed when they place the order.
        String error = validateProductForPurchase(sanPhamChiTiet, requestedQuantity, false);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToShopping(request, "/khach-hang");
        }

        GioHang gioHang = currentCart == null ? getOrCreateActiveCart(customer, clientKey) : currentCart;
        GioHangChiTiet item = existingItem == null ? new GioHangChiTiet() : existingItem;
        item.setGioHang(gioHang);
        item.setSanPhamChiTiet(sanPhamChiTiet);
        item.setSoLuong(requestedQuantity);
        item.setDonGia(calculateProductDiscountedUnitPrice(sanPhamChiTiet, requestedQuantity));
        gioHangChiTietRepository.save(item);

        redirectAttributes.addFlashAttribute("success", "Đã thêm sản phẩm vào giỏ hàng.");
        return redirectToShopping(request, "/khach-hang/gio-hang");
    }

    @GetMapping("/gio-hang")
    @Transactional
    public String cart(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request,
            Model model) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        GioHang gioHang = findActiveCart(customer, clientKey);
        List<GioHangChiTiet> items = gioHang == null
                ? Collections.emptyList()
                : gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang);
        String productDiscountIssue = findProductDiscountIssue(items);
        refreshProductDiscountPrices(items);
        BigDecimal cartTotal = calculateCartTotal(items);
        boolean canUseDiscount = true;
        List<MaGiamGia> availableDiscounts = maGiamGiaRepository.findAllNotExpiredByOrderByIdDesc(LocalDateTime.now())
                .stream().filter(MaGiamGia::isGiamGiaHoaDon)
                .filter(discount -> discount.apDungChoKhachHang(customer)).toList();
        List<MaGiamGia> suggestedDiscounts = discountSelectionService.findSuggestedDiscounts(cartTotal).stream()
                .filter(discount -> discount.apDungChoKhachHang(customer)).toList();
        Map<Integer, BigDecimal> discountAmountsById = calculateDiscountAmountsById(availableDiscounts, items);
        Integer bestDiscountId = availableDiscounts.stream()
                .filter(discount -> discount.getId() != null && discountAmountsById.containsKey(discount.getId()))
                .max(Comparator.comparing(discount -> discountAmountsById.get(discount.getId())))
                .map(MaGiamGia::getId)
                .orElse(null);

        addCustomerAttributes(model, userDetails, customer, clientKey);
        model.addAttribute("gioHang", gioHang);
        model.addAttribute("items", items);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("maGiamGias", availableDiscounts);
        model.addAttribute("suggestedDiscounts", suggestedDiscounts);
        model.addAttribute("discountAmountsById", discountAmountsById);
        model.addAttribute("canUseDiscount", canUseDiscount);
        model.addAttribute("guestDiscountLoginMessage", GUEST_DISCOUNT_LOGIN_MESSAGE);
        model.addAttribute("productDiscountIssue", productDiscountIssue);
        model.addAttribute("paymentMethods", ThanhToanOptions.ONLINE_METHODS);
        addShippingAddressAttributes(model, customer);
        if (!model.containsAttribute("selectedDiscountId")) {
            // The online cart starts with the voucher that gives the largest real discount.
            // A choice sent back after a validation error remains untouched, so customers can
            // still deliberately use another voucher or select "Không áp dụng".
            model.addAttribute("selectedDiscountId", bestDiscountId);
        }
        if (!model.containsAttribute("selectedPaymentMethod")) {
            model.addAttribute("selectedPaymentMethod", ThanhToanOptions.CASH);
        }
        addGuestCustomerAttributes(model);
        return "khach-hang/gio-hang";
    }

    @PostMapping("/gio-hang/{idChiTiet}/cap-nhat")
    @Transactional
    public String updateCartItem(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idChiTiet,
            @RequestParam(name = "soLuong", required = false) Integer soLuong,
            HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        GioHang gioHang = findActiveCart(customer, clientKey);
        GioHangChiTiet item = gioHang == null
                ? null
                : gioHangChiTietRepository.findByIdAndGioHang(idChiTiet, gioHang).orElse(null);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm trong giỏ hàng.");
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        int currentQuantity = item.getSoLuong() == null ? 0 : item.getSoLuong();
        String error = validateProductForPurchase(item.getSanPhamChiTiet(), soLuong, true);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        item.setSoLuong(soLuong);
        item.setDonGia(calculateProductDiscountedUnitPrice(item.getSanPhamChiTiet(), soLuong));
        gioHangChiTietRepository.save(item);
        redirectAttributes.addFlashAttribute("success", "Cập nhật giỏ hàng thành công.");
        return redirectToShopping(request, "/khach-hang/gio-hang");
    }

    @PostMapping("/gio-hang/{idChiTiet}/xoa")
    @Transactional
    public String removeCartItem(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idChiTiet,
            HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        GioHang gioHang = findActiveCart(customer, clientKey);
        GioHangChiTiet item = gioHang == null
                ? null
                : gioHangChiTietRepository.findByIdAndGioHang(idChiTiet, gioHang).orElse(null);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm trong giỏ hàng.");
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        gioHangChiTietRepository.delete(item);
        redirectAttributes.addFlashAttribute("success", "Đã xóa sản phẩm khỏi giỏ hàng.");
        return redirectToShopping(request, "/khach-hang/gio-hang");
    }

    @PostMapping("/gio-hang/ket-thuc-phien")
    @ResponseBody
    @Transactional
    public void clearGuestCartWhenLeaving(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request) {
        if (findCurrentCustomer(userDetails) != null) {
            return;
        }
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);
        GioHang gioHang = findActiveCart(null, clientKey);
        if (gioHang == null) {
            return;
        }
        gioHangChiTietRepository.deleteAll(gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang));
        gioHangRepository.delete(gioHang);
    }

    @PostMapping("/dat-hang")
    @Transactional
    public String checkout(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "idMaGiamGia", required = false) Integer idMaGiamGia,
            @RequestParam(name = "idTinh", required = false) Integer idTinh,
            @RequestParam(name = "idHuyen", required = false) Integer idHuyen,
            @RequestParam(name = "idXa", required = false) Integer idXa,
            @RequestParam(name = "diaChiGiaoHang", required = false) String diaChiGiaoHang,
            @RequestParam(name = "phuongThucThanhToan", required = false) String phuongThucThanhToan,
            @RequestParam(name = "phuongThucVanChuyen", defaultValue = "TIEU_CHUAN") String phuongThucVanChuyen,
            @RequestParam(name = "tenKhachLe", required = false) String tenKhachLe,
            @RequestParam(name = "emailKhachLe", required = false) String emailKhachLe,
            @RequestParam(name = "sdtKhachLe", required = false) String sdtKhachLe,
            @RequestParam(name = "sdtNguoiNhan", required = false) String sdtNguoiNhan,
            @RequestParam(name = "luuDiaChiMoi", defaultValue = "false") boolean luuDiaChiMoi,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);
        String normalizedGuestName = StringUtils.trimWhitespace(tenKhachLe);
        String normalizedGuestEmail = normalizeEmail(emailKhachLe);
        String normalizedGuestPhone = normalizePhone(sdtKhachLe);
        String normalizedRecipientPhone = customer == null
                ? normalizedGuestPhone
                : normalizePhone(sdtNguoiNhan);
        if (customer != null) {
            redirectAttributes.addFlashAttribute("sdtNguoiNhanValue", normalizedRecipientPhone);
        }

        GioHang gioHang = findActiveCart(customer, clientKey);
        List<GioHangChiTiet> items = gioHang == null
                ? Collections.emptyList()
                : gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang);
        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng đang trống, chưa thể đặt hàng.");
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }
        String productDiscountIssue = findProductDiscountIssue(items);
        if (productDiscountIssue != null) {
            redirectAttributes.addFlashAttribute("error", productDiscountIssue);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }
        String guestInfoError = validateGuestCustomerInfo(
                customer,
                normalizedGuestName,
                normalizedGuestEmail,
                normalizedGuestPhone);
        if (guestInfoError != null) {
            redirectAttributes.addFlashAttribute("error", guestInfoError);
            addGuestCustomerFlashAttributes(
                    redirectAttributes,
                    normalizedGuestName,
                    normalizedGuestEmail,
                    normalizedGuestPhone);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        for (GioHangChiTiet item : items) {
            SanPhamChiTiet variant = item.getSanPhamChiTiet();
            Integer latestStock = variant == null || variant.getId() == null
                    ? null : sanPhamChiTietRepository.lockAndGetCurrentStock(variant.getId());
            if (latestStock == null || latestStock <= 0) {
                redirectAttributes.addFlashAttribute("error", "Xin lỗi, sản phẩm vừa hết hàng. Vui lòng chọn sản phẩm khác.");
                return redirectToShopping(request, "/khach-hang/gio-hang");
            }
            if (item.getSoLuong() != null && item.getSoLuong() > latestStock) {
                redirectAttributes.addFlashAttribute("error", "Số lượng sản phẩm không được vượt quá tồn kho hiện có.");
                return redirectToShopping(request, "/khach-hang/gio-hang");
            }
            String error = validateProductForPurchase(variant, item.getSoLuong(), true);
            if (error != null) {
                redirectAttributes.addFlashAttribute("error", error);
                return redirectToShopping(request, "/khach-hang/gio-hang");
            }
        }
        refreshProductDiscountPrices(items);

        BigDecimal cartTotal = calculateCartTotal(items);
        Huyen huyenGiaoHang = findHuyen(idHuyen);
        Xa xaGiaoHang = findXa(idXa);
        String addressError = validateShippingAddress(idTinh, huyenGiaoHang, xaGiaoHang, diaChiGiaoHang);
        if (addressError != null) {
            addShippingAddressFlashAttributes(redirectAttributes, idTinh, idHuyen, idXa, diaChiGiaoHang);
            addGuestCustomerFlashAttributes(
                    redirectAttributes,
                    normalizedGuestName,
                    normalizedGuestEmail,
                    normalizedGuestPhone);
            redirectAttributes.addFlashAttribute("error", addressError);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        MaGiamGia selectedDiscount = findMaGiamGia(idMaGiamGia);
        BigDecimal eligibleDiscountSubtotal = calculateEligibleCartSubtotal(items, selectedDiscount);
        String discountError = validateMaGiamGia(idMaGiamGia, selectedDiscount, eligibleDiscountSubtotal, customer);
        if (discountError != null) {
            redirectAttributes.addFlashAttribute("error", discountError);
            redirectAttributes.addFlashAttribute("selectedDiscountId", idMaGiamGia);
            addShippingAddressFlashAttributes(redirectAttributes, idTinh, idHuyen, idXa, diaChiGiaoHang);
            addGuestCustomerFlashAttributes(
                    redirectAttributes,
                    normalizedGuestName,
                    normalizedGuestEmail,
                    normalizedGuestPhone);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }
        MaGiamGia maGiamGia = selectedDiscount;
        String paymentError = validatePaymentMethod(phuongThucThanhToan, customer != null);
        if (paymentError != null) {
            redirectAttributes.addFlashAttribute("error", paymentError);
            redirectAttributes.addFlashAttribute("selectedDiscountId", idMaGiamGia);
            redirectAttributes.addFlashAttribute("selectedPaymentMethod", phuongThucThanhToan);
            addShippingAddressFlashAttributes(redirectAttributes, idTinh, idHuyen, idXa, diaChiGiaoHang);
            addGuestCustomerFlashAttributes(
                    redirectAttributes,
                    normalizedGuestName,
                    normalizedGuestEmail,
                    normalizedGuestPhone);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        String paymentMethod = ThanhToanOptions.normalizeOnlineMethod(phuongThucThanhToan);
        ShippingCalculationResponse shipping;
        try {
            shipping = shippingCalculationService.calculate(new ShippingCalculationRequest(
                    idTinh, idHuyen, idXa, cartTotal, BigDecimal.valueOf(items.size()),
                    phuongThucVanChuyen));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            redirectAttributes.addFlashAttribute("selectedDiscountId", idMaGiamGia);
            redirectAttributes.addFlashAttribute("selectedPaymentMethod", phuongThucThanhToan);
            addShippingAddressFlashAttributes(redirectAttributes, idTinh, idHuyen, idXa, diaChiGiaoHang);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }
        if (customer != null) {
            String recipientPhoneError = validateRecipientPhone(normalizedRecipientPhone);
            if (recipientPhoneError != null) {
                redirectAttributes.addFlashAttribute("error", recipientPhoneError);
                return redirectToShopping(request, "/khach-hang/gio-hang");
            }
        }
        BigDecimal shippingFee = shipping.finalShippingFee();
        BigDecimal discountAmount = hoaDonTotalService.calculateDiscountAmount(maGiamGia, eligibleDiscountSubtotal);
        BigDecimal expectedTotal = cartTotal.subtract(discountAmount).add(shippingFee).max(BigDecimal.ZERO);
        if (ThanhToanOptions.WALLET.equals(paymentMethod)) {
            if (customer == null) {
                redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để thanh toán bằng số dư ví.");
                redirectAttributes.addFlashAttribute("selectedDiscountId", idMaGiamGia);
                redirectAttributes.addFlashAttribute("selectedPaymentMethod", phuongThucThanhToan);
                addShippingAddressFlashAttributes(redirectAttributes, idTinh, idHuyen, idXa, diaChiGiaoHang);
                addGuestCustomerFlashAttributes(
                        redirectAttributes,
                        normalizedGuestName,
                        normalizedGuestEmail,
                        normalizedGuestPhone);
                return redirectToShopping(request, "/khach-hang/gio-hang");
            }
            if (customer.getSoDu().compareTo(expectedTotal) < 0) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Số dư ví không đủ để thanh toán đơn hàng. Vui lòng nạp thêm tiền vào tài khoản.");
                redirectAttributes.addFlashAttribute("selectedDiscountId", idMaGiamGia);
                redirectAttributes.addFlashAttribute("selectedPaymentMethod", phuongThucThanhToan);
                addShippingAddressFlashAttributes(redirectAttributes, idTinh, idHuyen, idXa, diaChiGiaoHang);
                return redirectToShopping(request, "/khach-hang/gio-hang");
            }
        }
        shippingSchemaInitializer.ensureSchema();
        paymentSchemaInitializer.ensureSchema();
        guestCheckoutSchemaInitializer.ensureSchema();
        if (luuDiaChiMoi) {
            saveCustomerShippingAddress(customer, xaGiaoHang, diaChiGiaoHang, normalizedRecipientPhone);
        }

        HoaDon hoaDon = new HoaDon();
        hoaDon.setNguoiDung(customer);
        hoaDon.setKenhBan("ONLINE");
        if (customer == null) {
            hoaDon.setTenKhachLe(normalizedGuestName);
            hoaDon.setEmailKhachLe(normalizedGuestEmail);
            hoaDon.setSdtKhachLe(normalizedGuestPhone);
            hoaDon.setClientKeyKhachLe(clientKey);
        }
        hoaDon.setMaGiamGia(maGiamGia);
        hoaDon.setXaGiaoHang(xaGiaoHang);
        hoaDon.setDiaChiGiaoHang(StringUtils.trimWhitespace(diaChiGiaoHang));
        hoaDon.setSdtNguoiNhan(normalizedRecipientPhone);
        hoaDon.setPhiVanChuyenGoc(shipping.originalShippingFee());
        hoaDon.setGiamPhiVanChuyen(shipping.shippingDiscount());
        hoaDon.setPhiVanChuyen(shippingFee);
        hoaDon.setPhuongThucVanChuyen(shipping.shippingMethod());
        hoaDon.setDonViVanChuyen("Gold Goose Delivery");
        hoaDon.setNgayGiaoDuKien(shipping.estimatedDeliveryTo().atStartOfDay());
        hoaDon.setTrangThaiDon(INVOICE_WAITING);
        hoaDon.setPhuongThucThanhToan(paymentMethod);
        // Đơn online chỉ được ghi nhận đã thanh toán sau khi Admin xác nhận đơn.
        hoaDon.setTrangThaiThanhToan(ThanhToanOptions.UNPAID);
        hoaDon.setTongTien(BigDecimal.ZERO);
        HoaDon savedHoaDon = hoaDonRepository.save(hoaDon);
        savedHoaDon.setMaVanDon("GGD" + String.format("%08d", savedHoaDon.getId()));
        if (ThanhToanOptions.isOnlineMethod(paymentMethod)) {
            savedHoaDon.setMaThanhToan(buildPaymentCode(savedHoaDon));
        }
        savedHoaDon = hoaDonRepository.save(savedHoaDon);

        for (GioHangChiTiet cartItem : items) {
            SanPhamChiTiet sanPhamChiTiet = cartItem.getSanPhamChiTiet();
            HoaDonChiTiet hoaDonChiTiet = new HoaDonChiTiet();
            hoaDonChiTiet.setHoaDon(savedHoaDon);
            hoaDonChiTiet.setSanPhamChiTiet(sanPhamChiTiet);
            hoaDonChiTiet.setSoLuong(cartItem.getSoLuong());
            hoaDonChiTiet.setGia(cartItem.getDonGiaHienThi());
            hoaDonChiTietRepository.save(hoaDonChiTiet);

        }

        hoaDonTotalService.updateInvoiceTotal(savedHoaDon);
        if (ThanhToanOptions.WALLET.equals(paymentMethod)) {
            customer.setSoDu(customer.getSoDu().subtract(savedHoaDon.getTongTien()));
            nguoiDungRepository.save(customer);
        }
        consumeDiscountUsage(maGiamGia, savedHoaDon);
        gioHang.setTrangThai(ORDERED_CART);
        gioHangRepository.save(gioHang);

        notifyAdminsAboutOrder(savedHoaDon, "Đơn hàng mới", "Khách vừa đặt đơn hàng #" + savedHoaDon.getId() + ".");
        orderStatusEmailService.sendOrderCreated(
                savedHoaDon,
                hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(savedHoaDon));
        redirectAttributes.addFlashAttribute("success", "Đặt hàng thành công. Hóa đơn đang chờ xác nhận.");
        return redirectToShopping(request, "/khach-hang/don-hang/" + savedHoaDon.getId());
    }

    @PostMapping("/dia-chi/them")
    @Transactional
    public String addShippingAddress(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "idTinh", required = false) Integer idTinh,
            @RequestParam(name = "idHuyen", required = false) Integer idHuyen,
            @RequestParam(name = "idXa", required = false) Integer idXa,
            @RequestParam(name = "diaChiGiaoHang", required = false) String diaChiGiaoHang,
            @RequestParam(name = "sdtNguoiNhan", required = false) String sdtNguoiNhan,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        if (customer == null) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để lưu địa chỉ nhận hàng.");
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        Huyen huyenGiaoHang = findHuyen(idHuyen);
        Xa xaGiaoHang = findXa(idXa);
        String addressError = validateShippingAddress(idTinh, huyenGiaoHang, xaGiaoHang, diaChiGiaoHang);
        if (addressError != null) {
            redirectAttributes.addFlashAttribute("error", addressError);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        String recipientPhone = normalizePhone(sdtNguoiNhan);
        String recipientPhoneError = validateRecipientPhone(recipientPhone);
        if (recipientPhoneError != null) {
            redirectAttributes.addFlashAttribute("error", recipientPhoneError);
            redirectAttributes.addFlashAttribute("sdtNguoiNhanValue", recipientPhone);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        saveCustomerShippingAddress(customer, xaGiaoHang, diaChiGiaoHang, recipientPhone);
        redirectAttributes.addFlashAttribute("success", "Đã lưu địa chỉ nhận hàng.");
        return redirectToShopping(request, "/khach-hang/gio-hang");
    }

    @PostMapping("/dia-chi/cap-nhat")
    @Transactional
    public String updateShippingAddress(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "idDiaChi", required = false) Integer idDiaChi,
            @RequestParam(name = "idTinh", required = false) Integer idTinh,
            @RequestParam(name = "idHuyen", required = false) Integer idHuyen,
            @RequestParam(name = "idXa", required = false) Integer idXa,
            @RequestParam(name = "diaChiGiaoHang", required = false) String diaChiGiaoHang,
            @RequestParam(name = "sdtNguoiNhan", required = false) String sdtNguoiNhan,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        DiaChiVanChuyen address = findShippingAddressForCustomer(idDiaChi, customer).orElse(null);
        if (address == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy địa chỉ nhận hàng của bạn.");
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        Huyen huyenGiaoHang = findHuyen(idHuyen);
        Xa xaGiaoHang = findXa(idXa);
        String addressError = validateShippingAddress(idTinh, huyenGiaoHang, xaGiaoHang, diaChiGiaoHang);
        if (addressError != null) {
            redirectAttributes.addFlashAttribute("error", addressError);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        String recipientPhone = normalizePhone(sdtNguoiNhan);
        String recipientPhoneError = validateRecipientPhone(recipientPhone);
        if (recipientPhoneError != null) {
            redirectAttributes.addFlashAttribute("error", recipientPhoneError);
            redirectAttributes.addFlashAttribute("sdtNguoiNhanValue", recipientPhone);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        address.setXa(xaGiaoHang);
        address.setDiaChiChiTiet(StringUtils.trimWhitespace(diaChiGiaoHang));
        address.setSoDienThoai(recipientPhone);
        address.setTrangThai(true);
        diaChiVanChuyenRepository.save(address);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật địa chỉ nhận hàng.");
        return redirectToShopping(request, "/khach-hang/gio-hang");
    }

    @PostMapping("/dia-chi/{idDiaChi}/xoa")
    @Transactional
    public String deleteShippingAddress(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idDiaChi,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        DiaChiVanChuyen address = findShippingAddressForCustomer(idDiaChi, customer).orElse(null);
        if (address == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy địa chỉ nhận hàng của bạn.");
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        address.setTrangThai(false);
        diaChiVanChuyenRepository.save(address);
        redirectAttributes.addFlashAttribute("success", "Đã xóa địa chỉ nhận hàng.");
        return redirectToShopping(request, "/khach-hang/gio-hang");
    }

    @GetMapping("/don-hang")
    public String orders(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "trangThai", required = false, defaultValue = "tat-ca") String trangThai,
            HttpServletRequest request,
            Model model) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        addCustomerAttributes(model, userDetails, customer, clientKey);
        List<HoaDon> allOrders = customer == null
                ? hoaDonRepository.findByClientKeyKhachLeOrderByIdDesc(clientKey)
                : hoaDonRepository.findByNguoiDungOrderByIdDesc(customer);
        List<YeuCauTraHang> returnRequests = customer == null
                ? yeuCauTraHangRepository.findByHoaDon_ClientKeyKhachLeOrderByIdDesc(clientKey)
                : yeuCauTraHangRepository.findByNguoiDungOrderByIdDesc(customer);
        String selectedStatus = normalizeCustomerOrderStatusTab(trangThai);
        model.addAttribute("orders", filterCustomerOrdersByTab(allOrders, selectedStatus));
        model.addAttribute("returnRequests", returnRequests);
        model.addAttribute("allOrders", allOrders);
        model.addAttribute("orderStatusTabs", customerOrderStatusTabs());
        model.addAttribute("orderStatusCounts", customerOrderStatusCounts(allOrders, returnRequests));
        model.addAttribute("selectedOrderStatus", selectedStatus);
        return "khach-hang/don-hang";
    }

    @GetMapping("/don-hang/{idHoaDon}")
    public String orderDetail(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idHoaDon,
            HttpServletRequest request,
            Model model,
        RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        HoaDon hoaDon = findOrderForRequester(idHoaDon, customer, clientKey).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng của bạn.");
            return redirectToShopping(request, "/khach-hang/don-hang");
        }

        List<HoaDonChiTiet> items = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        BigDecimal subtotal = hoaDonTotalService.calculateSubtotal(hoaDon);
        BigDecimal discountAmount = hoaDonTotalService.calculateDiscountAmount(hoaDon);

        addCustomerAttributes(model, userDetails, customer, clientKey);
        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discountAmount", discountAmount);
        model.addAttribute("canCancelOrder", canCustomerCancel(hoaDon));
        model.addAttribute("canConfirmReceived", canCustomerConfirmReceived(hoaDon));
        model.addAttribute("canReturnOrder", canCustomerReturn(hoaDon));
        model.addAttribute("vietQrUrl", buildVietQrUrl(hoaDon));
        return "khach-hang/don-hang-chi-tiet";
    }

    @PostMapping("/don-hang/{idHoaDon}/huy")
    public String cancelOrder(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idHoaDon,
            HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        HoaDon hoaDon = findOrderForRequester(idHoaDon, customer, clientKey).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng của bạn.");
            return redirectToShopping(request, "/khach-hang/don-hang");
        }
        if (!canCustomerCancel(hoaDon)) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Chỉ được hủy đơn khi đơn đang chờ xác nhận hoặc đã xác nhận. Đơn đang giao hoặc đã giao không thể hủy.");
            return redirectToShopping(request, "/khach-hang/don-hang/" + idHoaDon);
        }

        hoaDonStatusService.updateStatus(hoaDon, HoaDonStatusService.CANCELLED_STATUS);
        notifyAdminsAboutOrder(hoaDon, "Khách hủy đơn", "Khách vừa hủy đơn hàng #" + hoaDon.getId() + ".");
        redirectAttributes.addFlashAttribute("success", "Đã hủy đơn hàng và hoàn lại số lượng sản phẩm.");
        return redirectToShopping(request, "/khach-hang/don-hang/" + idHoaDon);
    }

    @PostMapping("/don-hang/{idHoaDon}/da-nhan")
    public String confirmReceivedOrder(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idHoaDon,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        HoaDon hoaDon = findOrderForRequester(idHoaDon, customer, clientKey).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng của bạn.");
            return redirectToShopping(request, "/khach-hang/don-hang");
        }
        if (!canCustomerConfirmReceived(hoaDon)) {
            redirectAttributes.addFlashAttribute("error", "Chỉ xác nhận đã nhận hàng khi đơn hàng đang giao.");
            return redirectToShopping(request, "/khach-hang/don-hang/" + idHoaDon);
        }

        hoaDonStatusService.updateStatus(hoaDon, HoaDonStatusService.COMPLETED_STATUS);
        notifyAdminsAboutOrder(hoaDon, "Khách đã nhận hàng", "Khách xác nhận đã nhận đơn hàng #" + hoaDon.getId() + ".");
        redirectAttributes.addFlashAttribute("success", "Cảm ơn bạn đã xác nhận nhận hàng.");
        return redirectToShopping(request, "/khach-hang/don-hang/" + idHoaDon);
    }

    @PostMapping("/don-hang/{idHoaDon}/hoan-tra")
    public String returnOrder(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idHoaDon,
            HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        HoaDon hoaDon = findOrderForRequester(idHoaDon, customer, clientKey).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng của bạn.");
            return redirectToShopping(request, "/khach-hang/don-hang");
        }
        if (!canCustomerReturn(hoaDon)) {
            redirectAttributes.addFlashAttribute("error", "Chỉ được hoàn trả hàng sau khi đơn hàng đã giao thành công.");
            return redirectToShopping(request, "/khach-hang/don-hang/" + idHoaDon);
        }

        hoaDonStatusService.updateStatus(hoaDon, HoaDonStatusService.RETURNED_STATUS);
        notifyAdminsAboutOrder(hoaDon, "Khách yêu cầu hoàn trả", "Khách yêu cầu hoàn trả đơn hàng #" + hoaDon.getId() + ".");
        redirectAttributes.addFlashAttribute("success", "Yêu cầu hoàn hàng đã được ghi nhận. Vui lòng chờ 2-3 ngày để nhận lại tiền.");
        return redirectToShopping(request, "/khach-hang/don-hang/" + idHoaDon);
    }

    private void addShippingAddressAttributes(Model model, NguoiDung customer) {
        List<Tinh> tinhs = tinhRepository.findAllByOrderByTenTinhAsc().stream()
                .filter(tinh -> tinh.isDangHoatDong())
                .toList();
        List<Huyen> huyens = huyenRepository.findAllByOrderByTenHuyenAsc().stream()
                .filter(huyen -> huyen.isDangHoatDong()
                        && huyen.getTinh() != null
                        && huyen.getTinh().isDangHoatDong())
                .toList();
        List<Xa> xas = xaRepository.findAllByOrderByTenXaAsc().stream()
                .filter(xa -> xa.isDangHoatDong()
                        && xa.getHuyen() != null
                        && xa.getHuyen().isDangHoatDong()
                        && xa.getHuyen().getTinh() != null
                        && xa.getHuyen().getTinh().isDangHoatDong())
                .toList();
        Map<Integer, BigDecimal> shippingFeesByDistrict = huyens.stream()
                .filter(huyen -> huyen.getId() != null)
                .collect(Collectors.toMap(
                        Huyen::getId,
                        shippingFeeService::calculateShippingFee,
                        (firstFee, secondFee) -> firstFee));
        List<DiaChiVanChuyen> savedShippingAddresses = findSavedShippingAddresses(customer);
        DiaChiVanChuyen savedShippingAddress = savedShippingAddresses.stream().findFirst().orElse(null);

        model.addAttribute("tinhs", tinhs);
        model.addAttribute("huyens", huyens);
        model.addAttribute("xas", xas);
        model.addAttribute("savedShippingAddress", savedShippingAddress);
        model.addAttribute("savedShippingAddresses", savedShippingAddresses);
        model.addAttribute("shippingFeesByDistrict", shippingFeesByDistrict);
        model.addAttribute("innerCityShippingFee", shippingFeeService.getInnerCityFee());
        model.addAttribute("suburbanShippingFee", shippingFeeService.getSuburbanFee());
        if (!model.containsAttribute("selectedTinhId")) {
            model.addAttribute("selectedTinhId", getSavedTinhId(savedShippingAddress));
        }
        if (!model.containsAttribute("selectedHuyenId")) {
            model.addAttribute("selectedHuyenId", getSavedHuyenId(savedShippingAddress));
        }
        if (!model.containsAttribute("selectedXaId")) {
            model.addAttribute("selectedXaId", getSavedXaId(savedShippingAddress));
        }
        if (!model.containsAttribute("diaChiGiaoHangValue")) {
            model.addAttribute(
                    "diaChiGiaoHangValue",
                    savedShippingAddress == null ? "" : savedShippingAddress.getDiaChiChiTiet());
        }
        if (!model.containsAttribute("sdtNguoiNhanValue")) {
            String savedPhone = savedShippingAddress == null ? null : savedShippingAddress.getSoDienThoai();
            model.addAttribute(
                    "sdtNguoiNhanValue",
                    StringUtils.hasText(savedPhone)
                            ? savedPhone
                            : (customer == null ? "" : customer.getSoDienThoai()));
        }
    }

    private List<DiaChiVanChuyen> findSavedShippingAddresses(NguoiDung customer) {
        if (customer == null) {
            return Collections.emptyList();
        }
        return diaChiVanChuyenRepository.findByNguoiDungOrderByIdDesc(customer).stream()
                .filter(this::isUsableShippingAddress)
                .toList();
    }

    private Optional<DiaChiVanChuyen> findShippingAddressForCustomer(Integer idDiaChi, NguoiDung customer) {
        if (idDiaChi == null || customer == null || customer.getId() == null) {
            return Optional.empty();
        }
        return diaChiVanChuyenRepository.findById(idDiaChi)
                .filter(address -> address.getNguoiDung() != null)
                .filter(address -> Objects.equals(address.getNguoiDung().getId(), customer.getId()));
    }

    private boolean isUsableShippingAddress(DiaChiVanChuyen address) {
        if (address == null || !address.isDangHoatDong()) {
            return false;
        }
        Xa xa = address.getXa();
        Huyen huyen = xa == null ? null : xa.getHuyen();
        Tinh tinh = huyen == null ? null : huyen.getTinh();
        return xa != null
                && xa.isDangHoatDong()
                && huyen != null
                && huyen.isDangHoatDong()
                && tinh != null
                && tinh.isDangHoatDong()
                && StringUtils.hasText(address.getDiaChiChiTiet());
    }

    private Integer getSavedTinhId(DiaChiVanChuyen address) {
        if (!isUsableShippingAddress(address)) {
            return null;
        }
        return address.getXa().getHuyen().getTinh().getId();
    }

    private Integer getSavedHuyenId(DiaChiVanChuyen address) {
        if (!isUsableShippingAddress(address)) {
            return null;
        }
        return address.getXa().getHuyen().getId();
    }

    private Integer getSavedXaId(DiaChiVanChuyen address) {
        if (!isUsableShippingAddress(address)) {
            return null;
        }
        return address.getXa().getId();
    }

    private void saveCustomerShippingAddress(
            NguoiDung customer,
            Xa xa,
            String diaChiGiaoHang,
            String soDienThoai) {
        String trimmedAddress = StringUtils.trimWhitespace(diaChiGiaoHang);
        if (customer == null || xa == null || !StringUtils.hasText(trimmedAddress)) {
            return;
        }

        List<DiaChiVanChuyen> savedAddresses = diaChiVanChuyenRepository.findByNguoiDungOrderByIdDesc(customer);
        DiaChiVanChuyen selectedAddress = savedAddresses.stream()
                .filter(address -> isSameShippingAddress(address, xa, trimmedAddress))
                .findFirst()
                .orElseGet(DiaChiVanChuyen::new);
        selectedAddress.setNguoiDung(customer);
        selectedAddress.setXa(xa);
        selectedAddress.setDiaChiChiTiet(trimmedAddress);
        selectedAddress.setSoDienThoai(soDienThoai);
        selectedAddress.setTrangThai(true);
        diaChiVanChuyenRepository.save(selectedAddress);
    }

    private boolean isSameShippingAddress(DiaChiVanChuyen address, Xa xa, String diaChiGiaoHang) {
        if (address == null || address.getXa() == null || xa == null) {
            return false;
        }
        String savedAddress = StringUtils.trimWhitespace(address.getDiaChiChiTiet());
        return Objects.equals(address.getXa().getId(), xa.getId())
                && savedAddress != null
                && savedAddress.equalsIgnoreCase(diaChiGiaoHang);
    }

    private void addGuestCustomerAttributes(Model model) {
        if (!model.containsAttribute("tenKhachLeValue")) {
            model.addAttribute("tenKhachLeValue", "");
        }
        if (!model.containsAttribute("emailKhachLeValue")) {
            model.addAttribute("emailKhachLeValue", "");
        }
        if (!model.containsAttribute("sdtKhachLeValue")) {
            model.addAttribute("sdtKhachLeValue", "");
        }
    }

    private String validateGuestCustomerInfo(NguoiDung customer, String hoTen, String email, String phone) {
        if (customer != null) {
            return null;
        }
        if (!StringUtils.hasText(hoTen)) {
            return "Vui lòng nhập họ tên khách hàng.";
        }
        if (hoTen.length() < 2 || hoTen.length() > 150) {
            return "Họ tên khách hàng phải từ 2 đến 150 ký tự.";
        }
        if (!StringUtils.hasText(email)) {
            return "Vui lòng nhập email khách hàng.";
        }
        if (email.length() > 150 || !EMAIL_PATTERN.matcher(email).matches()) {
            return "Email khách hàng không đúng định dạng.";
        }
        if (!StringUtils.hasText(phone)) {
            return "Vui lòng nhập số điện thoại khách hàng.";
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return "Số điện thoại khách hàng phải bắt đầu bằng 0 và gồm đúng 10 chữ số.";
        }
        return null;
    }

    private void addGuestCustomerFlashAttributes(
            RedirectAttributes redirectAttributes,
            String hoTen,
            String email,
            String phone) {
        redirectAttributes.addFlashAttribute("tenKhachLeValue", hoTen);
        redirectAttributes.addFlashAttribute("emailKhachLeValue", email);
        redirectAttributes.addFlashAttribute("sdtKhachLeValue", phone);
    }

    private boolean canCustomerCancel(HoaDon hoaDon) {
        if (hoaDon == null) {
            return false;
        }
        String status = hoaDon.getTrangThaiDon();
        return INVOICE_WAITING.equals(status) || INVOICE_CONFIRMED.equals(status);
    }

    private boolean canCustomerConfirmReceived(HoaDon hoaDon) {
        return hoaDon != null && INVOICE_SHIPPING.equals(hoaDon.getTrangThaiDon());
    }

    private boolean canCustomerReturn(HoaDon hoaDon) {
        return hoaDon != null && INVOICE_COMPLETED.equals(hoaDon.getTrangThaiDon());
    }

    private Map<String, String> customerOrderStatusTabs() {
        Map<String, String> tabs = new LinkedHashMap<>();
        tabs.put("tat-ca", "T\u1ea5t c\u1ea3");
        tabs.put("cho-xac-nhan", "Ch\u1edd x\u00e1c nh\u1eadn");
        tabs.put("da-xac-nhan", "\u0110\u00e3 x\u00e1c nh\u1eadn");
        tabs.put("dang-giao", "\u0110ang giao");
        tabs.put("da-nhan-hang", "\u0110\u00e3 nh\u1eadn h\u00e0ng");
        tabs.put("tra-hang", "Tr\u1ea3 h\u00e0ng");
        tabs.put("da-huy", "\u0110\u00e3 h\u1ee7y");
        return tabs;
    }
    private String normalizeCustomerOrderStatusTab(String statusTab) {
        return customerOrderStatusTabs().containsKey(statusTab) ? statusTab : "tat-ca";
    }

    private List<HoaDon> filterCustomerOrdersByTab(List<HoaDon> orders, String statusTab) {
        if (orders == null || "tat-ca".equals(statusTab)) {
            return orders == null ? List.of() : orders;
        }
        return orders.stream()
                .filter(order -> isOrderInCustomerStatusTab(order, statusTab))
                .toList();
    }

    private Map<String, Long> customerOrderStatusCounts(List<HoaDon> orders, List<YeuCauTraHang> returnRequests) {
        Map<String, Long> counts = new LinkedHashMap<>();
        List<HoaDon> safeOrders = orders == null ? List.of() : orders;
        customerOrderStatusTabs().keySet().forEach(key -> counts.put(key, 0L));
        counts.put("tat-ca", (long) safeOrders.size());
        counts.put("tra-hang", returnRequests == null ? 0L : (long) returnRequests.size());
        for (HoaDon order : safeOrders) {
            for (String key : customerOrderStatusTabs().keySet()) {
                if (!"tat-ca".equals(key) && !"tra-hang".equals(key) && isOrderInCustomerStatusTab(order, key)) {
                    counts.put(key, counts.get(key) + 1);
                    break;
                }
            }
        }
        return counts;
    }

    private boolean isOrderInCustomerStatusTab(HoaDon order, String statusTab) {
        if (order == null) {
            return false;
        }
        String status = order.getTrangThaiDon();
        return switch (statusTab) {
            case "cho-xac-nhan" -> INVOICE_WAITING.equals(status);
            case "da-xac-nhan" -> INVOICE_CONFIRMED.equals(status);
            case "dang-giao" -> INVOICE_SHIPPING.equals(status);
            case "da-nhan-hang" -> INVOICE_COMPLETED.equals(status);
            case "tra-hang" -> "HOAN_TRA".equals(status);
            case "da-huy" -> "HUY".equals(status);
            default -> true;
        };
    }

    private String redirectToShopping(HttpServletRequest request, String path) {
        return "redirect:" + ShoppingClientContext.appendClientKey(request, path);
    }

    private String redirectManagementAccountIfNeeded() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        if (hasAuthority(authentication, "ROLE_KHACH_HANG")) {
            return null;
        }
        if (hasAuthority(authentication, "ROLE_ADMIN")
                || hasAuthority(authentication, "ROLE_NHAN_VIEN")) {
            return "redirect:/mua-hang/dang-nhap?roleError=true";
        }
        return null;
    }

    private boolean hasAuthority(Authentication authentication, String authority) {
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> authority.equals(grantedAuthority.getAuthority()));
    }

    private void addCustomerAttributes(
            Model model,
            SneakerUserDetails userDetails,
            NguoiDung customer,
            String clientKey) {
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("loggedInCustomer", customer != null);
        model.addAttribute("cartItemCount", countCartItems(customer, clientKey));
        model.addAttribute("customerBalance", customer == null ? BigDecimal.ZERO : customer.getSoDu());
    }

    private String validateTopUpAmount(BigDecimal amount) {
        if (amount == null) {
            return "Vui lòng nhập số tiền cần nạp.";
        }
        if (amount.compareTo(MIN_WALLET_TOP_UP) < 0) {
            return "Số tiền nạp tối thiểu là 1,000 đ.";
        }
        if (amount.compareTo(MAX_WALLET_TOP_UP) > 0) {
            return "Số tiền nạp tối đa là 100,000,000 đ mỗi lần.";
        }
        return null;
    }

    private void addWalletAttributes(Model model, NguoiDung customer) {
        customerWalletSchemaInitializer.ensureSchema();
        model.addAttribute("topUpHistory", napTienRepository.findByNguoiDungOrderByIdDesc(customer));
        model.addAttribute("minTopUpAmount", MIN_WALLET_TOP_UP);
        model.addAttribute("maxTopUpAmount", MAX_WALLET_TOP_UP);
        model.addAttribute("dailyTopUpLimit", DAILY_WALLET_TOP_UP_LIMIT);
        model.addAttribute("walletPaymentGateway", WALLET_PAYMENT_GATEWAY);
    }

    private String generateTopUpCode() {
        return "D" + java.util.UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 11)
                .toUpperCase(Locale.ROOT);
    }

    private String buildTopUpVietQrUrl(NapTien napTien) {
        if (napTien == null) {
            return "https://img.vietqr.io/image/MB-0344526861-compact2.png?amount=0";
        }
        BigDecimal amount = napTien.getSoTien().max(BigDecimal.ZERO).setScale(0, RoundingMode.HALF_UP);
        String paymentContent = "GG " + napTien.getMaDon();
        String encodedPaymentContent = URLEncoder.encode(paymentContent, StandardCharsets.UTF_8);
        return "https://img.vietqr.io/image/MB-0344526861-compact2.png"
                + "?amount=" + amount.toPlainString()
                + "&addInfo=" + encodedPaymentContent
                + "&accountName=Golden%20Goose";
    }

    private String buildVietQrUrl(HoaDon hoaDon) {
        if (hoaDon == null || hoaDon.getTongTien() == null) {
            return "https://img.vietqr.io/image/MB-0344526861-compact2.png?amount=0";
        }
        BigDecimal amount = hoaDon.getTongTien().max(BigDecimal.ZERO).setScale(0, RoundingMode.HALF_UP);
        String paymentCode = StringUtils.hasText(hoaDon.getMaThanhToan())
                ? hoaDon.getMaThanhToan()
                : "GG" + hoaDon.getId();
        String encodedPaymentCode = URLEncoder.encode(paymentCode, StandardCharsets.UTF_8);
        return "https://img.vietqr.io/image/MB-0344526861-compact2.png"
                + "?amount=" + amount.toPlainString()
                + "&addInfo=" + encodedPaymentCode
                + "&accountName=Golden%20Goose";
    }

    private NguoiDung findCurrentCustomer(SneakerUserDetails userDetails) {
        if (userDetails == null || !CUSTOMER_ROLE.equals(userDetails.getRoleCode())) {
            return null;
        }
        return nguoiDungRepository.findById(userDetails.getId())
                .filter(NguoiDung::isDangHoatDong)
                .orElse(null);
    }

    private GioHang findActiveCart(NguoiDung customer, String clientKey) {
        if (customer != null) {
            return gioHangRepository.findFirstByNguoiDungAndTrangThaiIgnoreCase(customer, ACTIVE_CART).orElse(null);
        }
        if (!StringUtils.hasText(clientKey)) {
            return null;
        }
        return gioHangRepository.findFirstByClientKeyAndTrangThaiIgnoreCase(clientKey, ACTIVE_CART).orElse(null);
    }

    private GioHang getOrCreateActiveCart(NguoiDung customer, String clientKey) {
        GioHang existingCart = findActiveCart(customer, clientKey);
        if (existingCart != null) {
            return existingCart;
        }

        GioHang gioHang = new GioHang();
        gioHang.setNguoiDung(customer);
        if (customer == null) {
            gioHang.setClientKey(clientKey);
        }
        gioHang.setTrangThai(ACTIVE_CART);
        guestCheckoutSchemaInitializer.ensureSchema();
        return gioHangRepository.save(gioHang);
    }

    private SanPhamChiTiet findProductDetail(Integer idSanPhamChiTiet) {
        return idSanPhamChiTiet == null
                ? null
                : sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
    }

    private MaGiamGia findMaGiamGia(Integer idMaGiamGia) {
        return idMaGiamGia == null ? null : maGiamGiaRepository.findById(idMaGiamGia).orElse(null);
    }

    private Huyen findHuyen(Integer idHuyen) {
        return idHuyen == null ? null : huyenRepository.findById(idHuyen).orElse(null);
    }

    private Xa findXa(Integer idXa) {
        return idXa == null ? null : xaRepository.findById(idXa).orElse(null);
    }

    private Optional<HoaDon> findOrderForRequester(Integer idHoaDon, NguoiDung customer, String clientKey) {
        if (customer != null) {
            return hoaDonRepository.findByIdAndNguoiDung(idHoaDon, customer);
        }
        if (!StringUtils.hasText(clientKey)) {
            return Optional.empty();
        }
        return hoaDonRepository.findByIdAndClientKeyKhachLe(idHoaDon, clientKey);
    }

    private void notifyAdminsAboutOrder(HoaDon hoaDon, String title, String content) {
        if (hoaDon == null || hoaDon.getId() == null) {
            return;
        }
        thongBaoService.notifyAdmins(title, content, "/admin/hoa-don/" + hoaDon.getId() + "/chi-tiet");
    }

    private String normalizeEmail(String email) {
        String trimmedEmail = StringUtils.trimWhitespace(email);
        return trimmedEmail == null ? null : trimmedEmail.toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        return phone.replaceAll("\\s+", "");
    }

    private String validateProductForPurchase(SanPhamChiTiet sanPhamChiTiet, Integer quantity, boolean validateStock) {
        if (sanPhamChiTiet == null) {
            return "Vui lòng chọn sản phẩm.";
        }
        SanPham sanPham = sanPhamChiTiet.getSanPham();
        if (!sanPhamChiTiet.isDangHoatDong() || sanPham == null || !sanPham.isDangHoatDong()) {
            return "Sản phẩm đã ngừng bán.";
        }
        if (sanPham.getDanhMuc() != null && !sanPham.getDanhMuc().isDangHoatDong()) {
            return "Hãng của sản phẩm đã ngừng hoạt động.";
        }
        if (sanPhamChiTiet.getGiaBan() == null || sanPhamChiTiet.getGiaBan().compareTo(BigDecimal.ZERO) <= 0) {
            return "Sản phẩm chưa có giá bán hợp lệ.";
        }
        if (quantity == null) {
            return "Số lượng không được để trống.";
        }
        if (quantity <= 0) {
            return "Số lượng phải lớn hơn 0.";
        }
        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        if (validateStock && quantity > stock) {
            return "Số lượng sản phẩm không được vượt quá tồn kho hiện có.";
        }

        return null;
    }

    private void normalizeCartQuantitiesToStock(List<GioHangChiTiet> items) {
        if (items == null) {
            return;
        }
        for (java.util.Iterator<GioHangChiTiet> iterator = items.iterator(); iterator.hasNext();) {
            GioHangChiTiet item = iterator.next();
            SanPhamChiTiet variant = item == null ? null : item.getSanPhamChiTiet();
            int stock = variant == null || variant.getSoLuong() == null ? 0 : variant.getSoLuong();
            if (stock <= 0) {
                gioHangChiTietRepository.delete(item);
                iterator.remove();
                continue;
            }
            int quantity = item.getSoLuong() == null ? 0 : item.getSoLuong();
            if (quantity > stock) {
                item.setSoLuong(stock);
                item.setDonGia(calculateProductDiscountedUnitPrice(variant, stock));
                gioHangChiTietRepository.save(item);
            }
        }
    }

    private String validateMaGiamGia(
            Integer idMaGiamGia,
            MaGiamGia maGiamGia,
            BigDecimal cartTotal,
            NguoiDung customer) {
        if (idMaGiamGia == null) {
            return null;
        }
        if (maGiamGia == null) {
            return "Mã giảm giá không tồn tại.";
        }
        if (!maGiamGia.isGiamGiaHoaDon()) {
            return "Mã giảm giá này chỉ áp dụng trực tiếp cho sản phẩm.";
        }
        if (!maGiamGia.apDungChoKhachHang(customer)) {
            return "Mã giảm giá cá nhân này không áp dụng cho tài khoản của bạn.";
        }
        if (!maGiamGia.isDangHoatDong()) {
            return "Mã giảm giá đã ngừng hoạt động.";
        }
        if (maGiamGia.isHetLuot()) {
            return "Mã giảm giá đã hết lượt sử dụng.";
        }
        LocalDateTime now = LocalDateTime.now();
        if (maGiamGia.getNgayBatDau() != null && maGiamGia.getNgayBatDau().isAfter(now)) {
            return "Mã giảm giá chưa đến ngày áp dụng.";
        }
        if (maGiamGia.getNgayKetThuc() != null && maGiamGia.getNgayKetThuc().isBefore(now)) {
            return "Mã giảm giá đã hết hạn.";
        }
        if (maGiamGia.getGiaTriToiThieu() != null && cartTotal.compareTo(maGiamGia.getGiaTriToiThieu()) < 0) {
            return "Đơn hàng chưa đạt giá trị tối thiểu để dùng mã giảm giá này.";
        }
        return null;
    }

    private String validateShippingAddress(Integer idTinh, Huyen huyen, Xa xa, String diaChiGiaoHang) {
        if (idTinh == null) {
            return "Vui lòng chọn tỉnh/thành phố giao hàng.";
        }
        if (huyen == null) {
            return "Vui lòng chọn quận/huyện giao hàng.";
        }
        if (xa == null) {
            return "Vui lòng chọn phường/xã giao hàng.";
        }
        if (huyen.getTinh() == null || !Objects.equals(huyen.getTinh().getId(), idTinh)) {
            return "Quận/huyện không thuộc tỉnh/thành phố đã chọn.";
        }
        if (xa.getHuyen() == null || !Objects.equals(xa.getHuyen().getId(), huyen.getId())) {
            return "Phường/xã không thuộc quận/huyện đã chọn.";
        }
        if (!huyen.isDangHoatDong()
                || !xa.isDangHoatDong()
                || huyen.getTinh() == null
                || !huyen.getTinh().isDangHoatDong()) {
            return "Địa chỉ giao hàng đã ngừng hoạt động.";
        }
        String trimmedAddress = StringUtils.trimWhitespace(diaChiGiaoHang);
        if (!StringUtils.hasText(trimmedAddress)) {
            return "Vui lòng nhập địa chỉ giao hàng chi tiết.";
        }
        if (trimmedAddress.length() > 255) {
            return "Địa chỉ giao hàng chi tiết không được vượt quá 255 ký tự.";
        }
        return null;
    }

    private String validatePaymentMethod(String phuongThucThanhToan, boolean loggedInCustomer) {
        if (!StringUtils.hasText(phuongThucThanhToan)) {
            return null;
        }
        if (!ThanhToanOptions.isValidOnlineMethod(phuongThucThanhToan)) {
            return "Phương thức thanh toán không hợp lệ.";
        }
        if (ThanhToanOptions.WALLET.equals(phuongThucThanhToan) && !loggedInCustomer) {
            return "Khách lẻ không thể thanh toán bằng số dư ví. Vui lòng chọn thanh toán khi nhận hàng hoặc thanh toán QR.";
        }
        return null;
    }

    private String validateRecipientPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return "Vui lòng nhập số điện thoại người nhận.";
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return "Số điện thoại người nhận phải bắt đầu bằng 0 và gồm đúng 10 chữ số.";
        }
        return null;
    }

    private String buildPaymentCode(HoaDon hoaDon) {
        String method = hoaDon.getPhuongThucThanhToan() == null
                ? ThanhToanOptions.CASH
                : hoaDon.getPhuongThucThanhToan();
        return "GG" + hoaDon.getId() + "-" + method;
    }

    private void addShippingAddressFlashAttributes(
            RedirectAttributes redirectAttributes,
            Integer idTinh,
            Integer idHuyen,
            Integer idXa,
            String diaChiGiaoHang) {
        redirectAttributes.addFlashAttribute("selectedTinhId", idTinh);
        redirectAttributes.addFlashAttribute("selectedHuyenId", idHuyen);
        redirectAttributes.addFlashAttribute("selectedXaId", idXa);
        redirectAttributes.addFlashAttribute("diaChiGiaoHangValue", StringUtils.trimWhitespace(diaChiGiaoHang));
    }

    private void consumeDiscountUsage(MaGiamGia maGiamGia, HoaDon hoaDon) {
        if (maGiamGia == null || hoaDon == null || !INVOICE_WAITING.equals(hoaDon.getTrangThaiDon())) {
            return;
        }

        int used = maGiamGia.getSoLuongDaDung() == null ? 0 : maGiamGia.getSoLuongDaDung();
        maGiamGia.setSoLuongDaDung(used + 1);
        maGiamGiaRepository.save(maGiamGia);
    }

    private BigDecimal calculateCartTotal(List<GioHangChiTiet> items) {
        return items.stream()
                .map(GioHangChiTiet::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void refreshProductDiscountPrices(List<GioHangChiTiet> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        for (GioHangChiTiet item : items) {
            if (item.getSanPhamChiTiet() == null || item.getSoLuong() == null || item.getSoLuong() <= 0) {
                continue;
            }
            item.setDonGia(calculateProductDiscountedUnitPrice(item.getSanPhamChiTiet(), item.getSoLuong()));
        }
        gioHangChiTietRepository.saveAll(items);
    }

    private BigDecimal calculateProductDiscountedUnitPrice(SanPhamChiTiet variant, Integer quantity) {
        if (variant == null || variant.getGiaBan() == null || variant.getGiaBan().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        int safeQuantity = quantity == null || quantity <= 0 ? 1 : quantity;
        BigDecimal subtotal = variant.getGiaBan().multiply(BigDecimal.valueOf(safeQuantity));
        BigDecimal greatestDiscount = maGiamGiaRepository.findAllNotExpiredByOrderByIdDesc(LocalDateTime.now()).stream()
                .filter(MaGiamGia::isGiamGiaSanPham)
                .filter(discount -> isProductDiscountApplicableToVariant(discount, variant))
                .filter(discount -> discountSelectionService.isUsable(discount, subtotal))
                .map(discount -> calculateProductUnitDiscountAmount(discount, variant.getGiaBan()))
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        greatestDiscount = greatestDiscount.max(
                dotGiamGiaPricingService.calculateBestUnitDiscount(variant, variant.getGiaBan()));
        return variant.getGiaBan().subtract(greatestDiscount).max(BigDecimal.ZERO);
    }

    private BigDecimal calculateProductUnitDiscountAmount(MaGiamGia discount, BigDecimal unitPrice) {
        if (discount == null || unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0
                || discount.getGiaTriGiam() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = "PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())
                ? unitPrice.multiply(discount.getGiaTriGiam())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
                : discount.getGiaTriGiam();
        if ("PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())
                && discount.getGiaTriGiamToiDa() != null
                && discount.getGiaTriGiamToiDa().compareTo(BigDecimal.ZERO) > 0) {
            amount = amount.min(discount.getGiaTriGiamToiDa());
        }
        return amount.min(unitPrice).max(BigDecimal.ZERO);
    }

    private String findProductDiscountIssue(List<GioHangChiTiet> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        for (GioHangChiTiet item : items) {
            SanPhamChiTiet variant = item.getSanPhamChiTiet();
            BigDecimal previousUnitPrice = item.getDonGia();
            if (variant == null || variant.getGiaBan() == null || previousUnitPrice == null) {
                continue;
            }
            BigDecimal currentUnitPrice = calculateProductDiscountedUnitPrice(variant, item.getSoLuong());
            if (previousUnitPrice.compareTo(currentUnitPrice) != 0) {
                if (previousUnitPrice.compareTo(variant.getGiaBan()) < 0
                        && currentUnitPrice.compareTo(variant.getGiaBan()) >= 0) {
                    return PRODUCT_DISCOUNT_UNAVAILABLE_MESSAGE;
                }
                return PRODUCT_DISCOUNT_CHANGED_MESSAGE;
            }
        }
        return null;
    }

    private boolean isProductDiscountApplicableToVariant(MaGiamGia discount, SanPhamChiTiet variant) {
        return discount != null && variant != null && variant.getId() != null
                && discount.isDangHoatDong() && !discount.isHetLuot()
                && discount.getSanPhamChiTiets().stream()
                .anyMatch(eligible -> variant.getId().equals(eligible.getId()));
    }

    private BigDecimal calculateEligibleCartSubtotal(List<GioHangChiTiet> items, MaGiamGia discount) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        java.util.Set<Integer> applicableVariantIds = discount == null ? java.util.Set.of() : discount.getSanPhamChiTiets().stream()
                .map(sanPhamChiTiet -> sanPhamChiTiet.getId())
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        return items.stream()
                .filter(item -> applicableVariantIds.isEmpty()
                        || (item.getSanPhamChiTiet() != null
                        && applicableVariantIds.contains(item.getSanPhamChiTiet().getId())))
                .map(GioHangChiTiet::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<Integer, BigDecimal> calculateDiscountAmountsById(
            List<MaGiamGia> discounts,
            List<GioHangChiTiet> items) {
        if (discounts == null || discounts.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Integer, BigDecimal> amounts = new HashMap<>();
        for (MaGiamGia discount : discounts) {
            BigDecimal eligibleSubtotal = calculateEligibleCartSubtotal(items, discount);
            if (discount == null || discount.getId() == null || !discountSelectionService.isUsable(discount, eligibleSubtotal)) {
                continue;
            }
            amounts.put(discount.getId(), discountSelectionService.calculateDiscountAmount(discount, eligibleSubtotal));
        }
        return amounts;
    }

    private int countCartItems(NguoiDung customer, String clientKey) {
        GioHang gioHang = findActiveCart(customer, clientKey);
        if (gioHang == null) {
            return 0;
        }
        return gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang)
                .stream()
                .map(GioHangChiTiet::getSoLuong)
                .filter(quantity -> quantity != null && quantity > 0)
                .reduce(0, Integer::sum);
    }

    private Map<Integer, String> buildProductImages(List<SanPhamCardView> products) {
        Map<Integer, String> productImages = new HashMap<>();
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
