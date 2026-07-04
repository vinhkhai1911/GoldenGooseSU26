package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.config.GuestCheckoutSchemaInitializer;
import com.example.datn_su26.config.PaymentSchemaInitializer;
import com.example.datn_su26.config.ShippingSchemaInitializer;
import com.example.datn_su26.dto.SanPhamCardView;
import com.example.datn_su26.entity.DiaChiVanChuyen;
import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.Tinh;
import com.example.datn_su26.entity.Xa;
import com.example.datn_su26.repository.DiaChiVanChuyenRepository;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.GioHangRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.HuyenRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.repository.TinhRepository;
import com.example.datn_su26.repository.XaRepository;
import com.example.datn_su26.service.DiscountSelectionService;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.HoaDonTotalService;
import com.example.datn_su26.service.ShippingFeeService;
import com.example.datn_su26.util.ThanhToanOptions;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/khach-hang")
public class KhachHangMuaHangController {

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
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0|\\+84)[0-9]{9,10}$");
    private static final String BACKORDER_NOTICE =
            "Sản phẩm hiện đã hết hàng hoặc không đủ số lượng. Vui lòng chờ 2-3 ngày để shop chuẩn bị sẵn hàng.";
    private static final int MAX_BACKORDER_STOCK_DEFICIT = 100;

    private final NguoiDungRepository nguoiDungRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final SanPhamRepository sanPhamRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final GioHangRepository gioHangRepository;
    private final GioHangChiTietRepository gioHangChiTietRepository;
    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final DiaChiVanChuyenRepository diaChiVanChuyenRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final TinhRepository tinhRepository;
    private final HuyenRepository huyenRepository;
    private final XaRepository xaRepository;
    private final HoaDonTotalService hoaDonTotalService;
    private final DiscountSelectionService discountSelectionService;
    private final ShippingFeeService shippingFeeService;
    private final ShippingSchemaInitializer shippingSchemaInitializer;
    private final PaymentSchemaInitializer paymentSchemaInitializer;
    private final GuestCheckoutSchemaInitializer guestCheckoutSchemaInitializer;
    private final HoaDonStatusService hoaDonStatusService;

    public KhachHangMuaHangController(
            NguoiDungRepository nguoiDungRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            SanPhamRepository sanPhamRepository,
            HinhAnhSanPhamRepository hinhAnhSanPhamRepository,
            GioHangRepository gioHangRepository,
            GioHangChiTietRepository gioHangChiTietRepository,
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            DiaChiVanChuyenRepository diaChiVanChuyenRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            TinhRepository tinhRepository,
            HuyenRepository huyenRepository,
            XaRepository xaRepository,
            HoaDonTotalService hoaDonTotalService,
            DiscountSelectionService discountSelectionService,
            ShippingFeeService shippingFeeService,
            ShippingSchemaInitializer shippingSchemaInitializer,
            PaymentSchemaInitializer paymentSchemaInitializer,
            GuestCheckoutSchemaInitializer guestCheckoutSchemaInitializer,
            HoaDonStatusService hoaDonStatusService) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.hinhAnhSanPhamRepository = hinhAnhSanPhamRepository;
        this.gioHangRepository = gioHangRepository;
        this.gioHangChiTietRepository = gioHangChiTietRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.diaChiVanChuyenRepository = diaChiVanChuyenRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.tinhRepository = tinhRepository;
        this.huyenRepository = huyenRepository;
        this.xaRepository = xaRepository;
        this.hoaDonTotalService = hoaDonTotalService;
        this.discountSelectionService = discountSelectionService;
        this.shippingFeeService = shippingFeeService;
        this.shippingSchemaInitializer = shippingSchemaInitializer;
        this.paymentSchemaInitializer = paymentSchemaInitializer;
        this.guestCheckoutSchemaInitializer = guestCheckoutSchemaInitializer;
        this.hoaDonStatusService = hoaDonStatusService;
    }

    @ModelAttribute("clientKey")
    public String clientKey(HttpServletRequest request) {
        return ShoppingClientContext.resolveOrCreateClientKey(request);
    }

    @GetMapping
    public String shop(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @RequestParam(name = "keyword", required = false) String keyword,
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
        List<SanPhamCardView> productCards = buildProductCards(products, variants);

        addCustomerAttributes(model, userDetails, customer, ShoppingClientContext.resolveOrCreateClientKey(request));
        model.addAttribute("products", products);
        model.addAttribute("productCards", productCards);
        model.addAttribute("productImages", buildProductImages(productCards));
        model.addAttribute("keyword", trimmedKeyword);
        return "khach-hang/dashboard";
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
            boolean cheaper = variant.getGiaBan() != null
                    && (currentVariant == null || currentVariant.getGiaBan() == null
                            || variant.getGiaBan().compareTo(currentVariant.getGiaBan()) < 0);
            if (current == null || currentVariant == null || cheaper) {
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
        String error = validateProductForPurchase(sanPhamChiTiet, requestedQuantity, 0);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToShopping(request, "/khach-hang");
        }

        GioHang gioHang = currentCart == null ? getOrCreateActiveCart(customer, clientKey) : currentCart;
        GioHangChiTiet item = existingItem == null ? new GioHangChiTiet() : existingItem;
        item.setGioHang(gioHang);
        item.setSanPhamChiTiet(sanPhamChiTiet);
        item.setSoLuong(requestedQuantity);
        gioHangChiTietRepository.save(item);

        redirectAttributes.addFlashAttribute("success", "Đã thêm sản phẩm vào giỏ hàng.");
        if (isQuantityAboveStock(sanPhamChiTiet, requestedQuantity)) {
            redirectAttributes.addFlashAttribute("backorderNotice", BACKORDER_NOTICE);
        }
        return redirectToShopping(request, "/khach-hang/gio-hang");
    }

    @GetMapping("/gio-hang")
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
        boolean hasBackorderItems = hasBackorderCartItems(items);
        BigDecimal cartTotal = calculateCartTotal(items);
        boolean canUseDiscount = customer != null;
        List<MaGiamGia> availableDiscounts = canUseDiscount
                ? maGiamGiaRepository.findAllByOrderByIdDesc()
                : Collections.emptyList();
        List<MaGiamGia> suggestedDiscounts = canUseDiscount
                ? discountSelectionService.findSuggestedDiscounts(cartTotal)
                : Collections.emptyList();
        Map<Integer, BigDecimal> discountAmountsById = calculateDiscountAmountsById(availableDiscounts, cartTotal);

        addCustomerAttributes(model, userDetails, customer, clientKey);
        model.addAttribute("gioHang", gioHang);
        model.addAttribute("items", items);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("maGiamGias", availableDiscounts);
        model.addAttribute("suggestedDiscounts", suggestedDiscounts);
        model.addAttribute("discountAmountsById", discountAmountsById);
        model.addAttribute("canUseDiscount", canUseDiscount);
        model.addAttribute("guestDiscountLoginMessage", GUEST_DISCOUNT_LOGIN_MESSAGE);
        model.addAttribute("paymentMethods", ThanhToanOptions.ONLINE_METHODS);
        if (hasBackorderItems) {
            model.addAttribute("backorderNotice", BACKORDER_NOTICE);
        }
        addShippingAddressAttributes(model, customer);
        if (!model.containsAttribute("selectedDiscountId")) {
            model.addAttribute("selectedDiscountId", null);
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
        String error = validateProductForPurchase(item.getSanPhamChiTiet(), soLuong, currentQuantity);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }

        item.setSoLuong(soLuong);
        gioHangChiTietRepository.save(item);
        if (isQuantityAboveStock(item.getSanPhamChiTiet(), soLuong)) {
            redirectAttributes.addFlashAttribute("backorderNotice", BACKORDER_NOTICE);
        }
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
            @RequestParam(name = "tenKhachLe", required = false) String tenKhachLe,
            @RequestParam(name = "emailKhachLe", required = false) String emailKhachLe,
            @RequestParam(name = "sdtKhachLe", required = false) String sdtKhachLe,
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

        GioHang gioHang = findActiveCart(customer, clientKey);
        List<GioHangChiTiet> items = gioHang == null
                ? Collections.emptyList()
                : gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang);
        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng đang trống, chưa thể đặt hàng.");
            return redirectToShopping(request, "/khach-hang/gio-hang");
        }
        if (customer == null && idMaGiamGia != null) {
            redirectAttributes.addFlashAttribute("error", GUEST_DISCOUNT_LOGIN_MESSAGE);
            redirectAttributes.addFlashAttribute("selectedPaymentMethod", phuongThucThanhToan);
            addShippingAddressFlashAttributes(redirectAttributes, idTinh, idHuyen, idXa, diaChiGiaoHang);
            addGuestCustomerFlashAttributes(
                    redirectAttributes,
                    normalizedGuestName,
                    normalizedGuestEmail,
                    normalizedGuestPhone);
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
            String error = validateProductForPurchase(item.getSanPhamChiTiet(), item.getSoLuong(), item.getSoLuong());
            if (error != null) {
                redirectAttributes.addFlashAttribute("error", error);
                return redirectToShopping(request, "/khach-hang/gio-hang");
            }
        }

        boolean hasBackorderItems = hasBackorderCartItems(items);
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
        String discountError = customer == null ? null : validateMaGiamGia(idMaGiamGia, selectedDiscount, cartTotal);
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
        MaGiamGia maGiamGia = customer == null
                ? null
                : selectedDiscount;
        String paymentError = validatePaymentMethod(phuongThucThanhToan);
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
        shippingSchemaInitializer.ensureSchema();
        paymentSchemaInitializer.ensureSchema();
        guestCheckoutSchemaInitializer.ensureSchema();
        if (luuDiaChiMoi) {
            saveCustomerShippingAddress(customer, xaGiaoHang, diaChiGiaoHang);
        }

        HoaDon hoaDon = new HoaDon();
        hoaDon.setNguoiDung(customer);
        if (customer == null) {
            hoaDon.setTenKhachLe(normalizedGuestName);
            hoaDon.setEmailKhachLe(normalizedGuestEmail);
            hoaDon.setSdtKhachLe(normalizedGuestPhone);
            hoaDon.setClientKeyKhachLe(clientKey);
        }
        hoaDon.setMaGiamGia(maGiamGia);
        hoaDon.setXaGiaoHang(xaGiaoHang);
        hoaDon.setDiaChiGiaoHang(StringUtils.trimWhitespace(diaChiGiaoHang));
        hoaDon.setPhiVanChuyen(shippingFeeService.calculateShippingFee(xaGiaoHang));
        hoaDon.setTrangThaiDon(INVOICE_WAITING);
        hoaDon.setPhuongThucThanhToan(paymentMethod);
        hoaDon.setTrangThaiThanhToan(ThanhToanOptions.isOnlineMethod(paymentMethod)
                ? ThanhToanOptions.PENDING
                : ThanhToanOptions.UNPAID);
        hoaDon.setTongTien(BigDecimal.ZERO);
        HoaDon savedHoaDon = hoaDonRepository.save(hoaDon);
        if (ThanhToanOptions.isOnlineMethod(paymentMethod)) {
            savedHoaDon.setMaThanhToan(buildPaymentCode(savedHoaDon));
            savedHoaDon = hoaDonRepository.save(savedHoaDon);
        }

        for (GioHangChiTiet cartItem : items) {
            SanPhamChiTiet sanPhamChiTiet = cartItem.getSanPhamChiTiet();
            HoaDonChiTiet hoaDonChiTiet = new HoaDonChiTiet();
            hoaDonChiTiet.setHoaDon(savedHoaDon);
            hoaDonChiTiet.setSanPhamChiTiet(sanPhamChiTiet);
            hoaDonChiTiet.setSoLuong(cartItem.getSoLuong());
            hoaDonChiTiet.setGia(sanPhamChiTiet.getGiaBan());
            hoaDonChiTietRepository.save(hoaDonChiTiet);

        }

        hoaDonTotalService.updateInvoiceTotal(savedHoaDon);
        consumeDiscountUsage(maGiamGia, savedHoaDon);
        gioHang.setTrangThai(ORDERED_CART);
        gioHangRepository.save(gioHang);

        redirectAttributes.addFlashAttribute("success", "Đặt hàng thành công. Hóa đơn đang chờ xác nhận.");
        if (hasBackorderItems) {
            redirectAttributes.addFlashAttribute("backorderNotice", BACKORDER_NOTICE);
        }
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

        saveCustomerShippingAddress(customer, xaGiaoHang, diaChiGiaoHang);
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

        address.setXa(xaGiaoHang);
        address.setDiaChiChiTiet(StringUtils.trimWhitespace(diaChiGiaoHang));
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
            HttpServletRequest request,
            Model model) {
        String managementRedirect = redirectManagementAccountIfNeeded();
        if (managementRedirect != null) {
            return managementRedirect;
        }
        NguoiDung customer = findCurrentCustomer(userDetails);
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);

        addCustomerAttributes(model, userDetails, customer, clientKey);
        model.addAttribute(
                "orders",
                customer == null
                        ? hoaDonRepository.findByClientKeyKhachLeOrderByIdDesc(clientKey)
                        : hoaDonRepository.findByNguoiDungOrderByIdDesc(customer));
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
        BigDecimal discountAmount = hoaDonTotalService.calculateDiscountAmount(hoaDon.getMaGiamGia(), subtotal);

        addCustomerAttributes(model, userDetails, customer, clientKey);
        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discountAmount", discountAmount);
        model.addAttribute("canCancelOrder", canCustomerCancel(hoaDon));
        model.addAttribute("canConfirmReceived", canCustomerConfirmReceived(hoaDon));
        model.addAttribute("canReturnOrder", canCustomerReturn(hoaDon));
        if (hasBackorderOrderItems(hoaDon, items)) {
            model.addAttribute("backorderNotice", BACKORDER_NOTICE);
        }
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

    private void saveCustomerShippingAddress(NguoiDung customer, Xa xa, String diaChiGiaoHang) {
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
            return "Số điện thoại khách hàng không đúng định dạng.";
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

    private String validateProductForPurchase(SanPhamChiTiet sanPhamChiTiet, Integer quantity, int currentQuantity) {
        if (sanPhamChiTiet == null) {
            return "Vui lòng chọn sản phẩm.";
        }
        SanPham sanPham = sanPhamChiTiet.getSanPham();
        if (!sanPhamChiTiet.isDangHoatDong() || sanPham == null || !sanPham.isDangHoatDong()) {
            return "Sản phẩm đã ngừng bán.";
        }
        if (sanPham.getDanhMuc() != null && !sanPham.getDanhMuc().isDangHoatDong()) {
            return "Danh mục của sản phẩm đã ngừng hoạt động.";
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
        if (stock - quantity < -MAX_BACKORDER_STOCK_DEFICIT) {
            return "Số lượng đặt online không được làm tồn kho âm quá 100 sản phẩm.";
        }

        return null;
    }

    private boolean hasBackorderCartItems(List<GioHangChiTiet> items) {
        if (items == null || items.isEmpty()) {
            return false;
        }
        return items.stream()
                .anyMatch(item -> item != null && isQuantityAboveStock(item.getSanPhamChiTiet(), item.getSoLuong()));
    }

    private boolean hasBackorderOrderItems(HoaDon hoaDon, List<HoaDonChiTiet> items) {
        if (hoaDon == null || !hoaDon.isMuaOnline() || !hoaDon.isChoXacNhan() || items == null || items.isEmpty()) {
            return false;
        }
        return items.stream()
                .anyMatch(item -> item != null && isQuantityAboveStock(item.getSanPhamChiTiet(), item.getSoLuong()));
    }

    private boolean isQuantityAboveStock(SanPhamChiTiet sanPhamChiTiet, Integer quantity) {
        if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
            return false;
        }
        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        return quantity > stock;
    }

    private String validateMaGiamGia(Integer idMaGiamGia, MaGiamGia maGiamGia, BigDecimal cartTotal) {
        if (idMaGiamGia == null) {
            return null;
        }
        if (maGiamGia == null) {
            return "Mã giảm giá không tồn tại.";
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

    private String validatePaymentMethod(String phuongThucThanhToan) {
        if (!StringUtils.hasText(phuongThucThanhToan)) {
            return null;
        }
        if (!ThanhToanOptions.isValidOnlineMethod(phuongThucThanhToan)) {
            return "PhÆ°Æ¡ng thá»©c thanh toÃ¡n khÃ´ng há»£p lá»‡.";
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

    private Map<Integer, BigDecimal> calculateDiscountAmountsById(List<MaGiamGia> discounts, BigDecimal cartTotal) {
        if (discounts == null || discounts.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Integer, BigDecimal> amounts = new HashMap<>();
        for (MaGiamGia discount : discounts) {
            if (discount == null || discount.getId() == null || !discountSelectionService.isUsable(discount, cartTotal)) {
                continue;
            }
            amounts.put(discount.getId(), discountSelectionService.calculateDiscountAmount(discount, cartTotal));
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
