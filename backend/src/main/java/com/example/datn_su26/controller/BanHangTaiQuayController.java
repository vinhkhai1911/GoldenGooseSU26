package com.example.datn_su26.controller;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.config.PaymentSchemaInitializer;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import com.example.datn_su26.service.DiscountSelectionService;
import com.example.datn_su26.service.HoaDonTotalService;
import com.example.datn_su26.service.InventoryHistoryService;
import com.example.datn_su26.service.OrderStatusEmailService;
import com.example.datn_su26.util.ThanhToanOptions;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/nhan-vien/ban-hang-tai-quay")
public class BanHangTaiQuayController {

    private static final String BASE_PATH = "/nhan-vien/ban-hang-tai-quay";
    private static final String CUSTOMER_ROLE = "KHACH_HANG";
    private static final String WAITING_STATUS = "CHO_XAC_NHAN";
    private static final String CONFIRMED_STATUS = "DA_XAC_NHAN";
    private static final String COMPLETED_STATUS = "HOAN_THANH";
    private static final String CANCELLED_STATUS = "HUY";
    private static final int MAX_PENDING_COUNTER_INVOICES = 5;
    private static final int COUNTER_PRODUCT_PAGE_SIZE = 10;

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final HoaDonTotalService hoaDonTotalService;
    private final DiscountSelectionService discountSelectionService;
    private final DatabaseIdentityService databaseIdentityService;
    private final PaymentSchemaInitializer paymentSchemaInitializer;
    private final InventoryHistoryService inventoryHistoryService;
    private final OrderStatusEmailService orderStatusEmailService;

    public BanHangTaiQuayController(
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            HoaDonTotalService hoaDonTotalService,
            DiscountSelectionService discountSelectionService,
            DatabaseIdentityService databaseIdentityService,
            PaymentSchemaInitializer paymentSchemaInitializer,
            InventoryHistoryService inventoryHistoryService,
            OrderStatusEmailService orderStatusEmailService) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.hoaDonTotalService = hoaDonTotalService;
        this.discountSelectionService = discountSelectionService;
        this.databaseIdentityService = databaseIdentityService;
        this.paymentSchemaInitializer = paymentSchemaInitializer;
        this.inventoryHistoryService = inventoryHistoryService;
        this.orderStatusEmailService = orderStatusEmailService;
    }

    @GetMapping
    public String index(
            @RequestParam(name = "hoaDonId", required = false) Integer hoaDonId,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "idSanPham", required = false) Integer idSanPham,
            @RequestParam(name = "idKieuDang", required = false) Integer idKieuDang,
            @RequestParam(name = "idMauSac", required = false) Integer idMauSac,
            @RequestParam(name = "idKichThuoc", required = false) Integer idKichThuoc,
            @RequestParam(name = "giaTu", required = false) BigDecimal giaTu,
            @RequestParam(name = "giaDen", required = false) BigDecimal giaDen,
            @RequestParam(name = "productPage", defaultValue = "0") int productPage,
            @RequestParam(name = "showProducts", defaultValue = "false") boolean showProducts,
            @RequestParam(name = "autoPrint", defaultValue = "false") boolean autoPrint,
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(hoaDonId);
        if (hoaDonId != null && hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn tại quầy.");
            return "redirect:" + BASE_PATH;
        }

        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<SanPhamChiTiet> saleVariants = sanPhamChiTietRepository.findActiveForSale();
        List<SanPhamChiTiet> products = filterProductsForCounterSale(
                saleVariants,
                trimmedKeyword,
                idSanPham,
                idKieuDang,
                idMauSac,
                idKichThuoc,
                giaTu,
                giaDen);
        List<HoaDonChiTiet> items = hoaDon == null
                ? Collections.emptyList()
                : hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        if (hoaDon != null && hoaDon.isChoXacNhan()) {
            refreshProductDiscountedPrices(items);
            autoSelectBestDiscount(hoaDon, items);
            hoaDonTotalService.updateInvoiceTotal(hoaDon);
        }
        BigDecimal subtotal = hoaDon == null ? BigDecimal.ZERO : hoaDonTotalService.calculateSubtotal(hoaDon);
        BigDecimal discountAmount = hoaDon == null ? BigDecimal.ZERO : hoaDonTotalService.calculateDiscountAmount(hoaDon);
        List<MaGiamGia> allAvailableDiscounts = maGiamGiaRepository
                .findAllNotExpiredByOrderByIdDesc(LocalDateTime.now());
        List<MaGiamGia> availableDiscounts = allAvailableDiscounts.stream()
                .filter(MaGiamGia::isGiamGiaHoaDon)
                .toList();
        List<MaGiamGia> productDiscounts = allAvailableDiscounts.stream()
                .filter(MaGiamGia::isGiamGiaSanPham)
                .toList();
        Map<Integer, BigDecimal> discountAmountsById = calculateDiscountAmountsById(availableDiscounts, items);
        Map<Integer, BigDecimal> productDiscountedPrices = calculateProductDiscountedPrices(products, productDiscounts);
        Map<Integer, String> productDiscountBadges = calculateProductDiscountBadges(products, productDiscounts);
        products = products.stream()
                .sorted(Comparator
                        .comparing((SanPhamChiTiet variant) -> productDiscountedPrices.containsKey(variant.getId()))
                        .reversed()
                        .thenComparing(variant -> productDiscountSaving(variant, productDiscountedPrices), Comparator.reverseOrder())
                        .thenComparing(SanPhamChiTiet::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        int productTotalPages = Math.max(1, (int) Math.ceil((double) products.size() / COUNTER_PRODUCT_PAGE_SIZE));
        int currentProductPage = Math.min(Math.max(productPage, 0), productTotalPages - 1);
        int productFromIndex = currentProductPage * COUNTER_PRODUCT_PAGE_SIZE;
        int productToIndex = Math.min(productFromIndex + COUNTER_PRODUCT_PAGE_SIZE, products.size());
        List<SanPhamChiTiet> pagedProducts = products.subList(productFromIndex, productToIndex);
        List<MaGiamGia> suggestedDiscounts = availableDiscounts.stream()
                .filter(discount -> discount.getId() != null && discountAmountsById.containsKey(discount.getId()))
                .sorted(Comparator.comparing(
                        (MaGiamGia discount) -> discountAmountsById.get(discount.getId()),
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();

        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discountAmount", discountAmount);
        model.addAttribute("products", pagedProducts);
        model.addAttribute("productDiscountedPrices", productDiscountedPrices);
        model.addAttribute("productDiscountBadges", productDiscountBadges);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("idSanPham", idSanPham);
        model.addAttribute("idKieuDang", idKieuDang);
        model.addAttribute("idMauSac", idMauSac);
        model.addAttribute("idKichThuoc", idKichThuoc);
        model.addAttribute("giaTu", giaTu);
        model.addAttribute("giaDen", giaDen);
        model.addAttribute("productPage", currentProductPage);
        model.addAttribute("showProducts", showProducts);
        model.addAttribute("autoPrintReceipt", autoPrint && hoaDon != null
                && (COMPLETED_STATUS.equals(hoaDon.getTrangThaiDon())
                || CONFIRMED_STATUS.equals(hoaDon.getTrangThaiDon())));
        model.addAttribute("productTotalPages", productTotalPages);
        model.addAttribute("productTotalElements", products.size());
        model.addAttribute("saleProducts", distinctSaleProducts(saleVariants));
        model.addAttribute("saleStyles", distinctSaleStyles(saleVariants));
        model.addAttribute("saleColors", distinctSaleColors(saleVariants));
        model.addAttribute("saleSizes", distinctSaleSizes(saleVariants));
        model.addAttribute("customers", findCustomers());
        model.addAttribute("maGiamGias", availableDiscounts);
        model.addAttribute("suggestedDiscounts", suggestedDiscounts);
        model.addAttribute("bestSuggestedDiscount", suggestedDiscounts.isEmpty() ? null : suggestedDiscounts.get(0));
        model.addAttribute("discountAmountsById", discountAmountsById);
        model.addAttribute("paymentMethods", ThanhToanOptions.METHODS);
        model.addAttribute("activeInvoice", hoaDon != null && hoaDon.isChoXacNhan());
        long pendingInvoiceCount = hoaDonRepository.countPendingCounterInvoices(WAITING_STATUS);
        model.addAttribute("pendingInvoiceCount", pendingInvoiceCount);
        model.addAttribute("pendingCounterInvoices", hoaDonRepository.findPendingCounterInvoices(WAITING_STATUS));
        model.addAttribute("canCreatePendingInvoice", pendingInvoiceCount < MAX_PENDING_COUNTER_INVOICES);
        model.addAttribute("maxPendingCounterInvoices", MAX_PENDING_COUNTER_INVOICES);
        addPortalAttributes(model, userDetails, authentication);
        return "nhan-vien/ban-hang-tai-quay/index";
    }

    @PostMapping("/hoa-don")
    @Transactional
    public String createInvoice(
            @RequestParam(name = "idNguoiDung", required = false) Integer idNguoiDung,
            @RequestParam(name = "idMaGiamGia", required = false) Integer idMaGiamGia,
            RedirectAttributes redirectAttributes) {
        if (hoaDonRepository.countPendingCounterInvoices(WAITING_STATUS) >= MAX_PENDING_COUNTER_INVOICES) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Chỉ được tạo tối đa " + MAX_PENDING_COUNTER_INVOICES + " hóa đơn chờ tại quầy.");
            return "redirect:" + BASE_PATH;
        }

        NguoiDung customer = findCustomer(idNguoiDung);
        MaGiamGia discount = findMaGiamGia(idMaGiamGia);
        String error = validateCustomerAndDiscount(idNguoiDung, customer, idMaGiamGia, discount, BigDecimal.ZERO, false);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:" + BASE_PATH;
        }

        HoaDon duplicateInvoice = findDuplicatePendingCounterInvoice(customer, null);
        if (duplicateInvoice != null) {
            redirectAttributes.addFlashAttribute(
                    "info",
                    "Khách hàng này đã có hóa đơn chờ #" + duplicateInvoice.getId()
                            + ". Hệ thống đã mở hóa đơn hiện có để tránh tạo trùng.");
            return redirectToInvoice(duplicateInvoice);
        }

        HoaDon hoaDon = new HoaDon();
        hoaDon.setNguoiDung(customer);
        hoaDon.setKenhBan("TAI_QUAY");
        hoaDon.setMaGiamGia(discount);
        hoaDon.setTuDongChonMaGiamGia(idMaGiamGia == null);
        hoaDon.setTrangThaiDon(WAITING_STATUS);
        hoaDon.setTongTien(BigDecimal.ZERO);
        hoaDon.setPhiVanChuyen(BigDecimal.ZERO);
        paymentSchemaInitializer.ensureSchema();
        HoaDon savedHoaDon = hoaDonRepository.save(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Đã tạo hóa đơn tại quầy.");
        return redirectToInvoice(savedHoaDon);
    }

    @PostMapping("/{idHoaDon}/thong-tin")
    public String updateInvoiceInfo(
            @PathVariable Integer idHoaDon,
            @RequestParam(name = "idNguoiDung", required = false) Integer idNguoiDung,
            @RequestParam(name = "idMaGiamGia", required = false) Integer idMaGiamGia,
            @RequestParam(name = "discountSelectionManuallyChanged", defaultValue = "false") boolean discountSelectionManuallyChanged,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }

        NguoiDung customer = findCustomer(idNguoiDung);
        Integer currentDiscountId = hoaDon.getMaGiamGia() == null ? null : hoaDon.getMaGiamGia().getId();
        boolean manualDiscountChoice = discountSelectionManuallyChanged
                || !Objects.equals(idMaGiamGia, currentDiscountId);
        Integer discountIdToValidate = !manualDiscountChoice && customer == null ? null : idMaGiamGia;
        MaGiamGia discount = findMaGiamGia(discountIdToValidate);
        BigDecimal subtotal = hoaDonTotalService.calculateSubtotal(hoaDon);
        String error = validateCustomerAndDiscount(
                idNguoiDung, customer, discountIdToValidate, discount, subtotal, false);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToInvoice(hoaDon);
        }

        HoaDon duplicateInvoice = findDuplicatePendingCounterInvoice(customer, hoaDon.getId());
        if (duplicateInvoice != null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Khách hàng này đã có hóa đơn chờ #" + duplicateInvoice.getId()
                            + ". Vui lòng hoàn tất hoặc hủy hóa đơn đó trước khi gán khách hàng này cho hóa đơn hiện tại.");
            return redirectToInvoice(hoaDon);
        }

        hoaDon.setNguoiDung(customer);
        if (customer == null) {
            hoaDon.setMaGiamGia(null);
            hoaDon.setTuDongChonMaGiamGia(true);
        } else if (manualDiscountChoice) {
            hoaDon.setMaGiamGia(discount);
            hoaDon.setTuDongChonMaGiamGia(false);
        }
        clearCounterDeliveryInformation(hoaDon);
        autoSelectBestDiscount(hoaDon, hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
        hoaDonRepository.save(hoaDon);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin hóa đơn thành công.");
        return redirectToInvoice(hoaDon);
    }

    @PostMapping("/{idHoaDon}/them-san-pham")
    public String addProduct(
            @PathVariable Integer idHoaDon,
            @RequestParam(name = "idSanPhamChiTiet", required = false) Integer idSanPhamChiTiet,
            @RequestParam(name = "soLuong", required = false) Integer soLuong,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }

        SanPhamChiTiet sanPhamChiTiet = findSanPhamChiTiet(idSanPhamChiTiet);
        HoaDonChiTiet existingItem = sanPhamChiTiet == null
                ? null
                : hoaDonChiTietRepository.findByHoaDonAndSanPhamChiTiet(hoaDon, sanPhamChiTiet).orElse(null);
        int existingQuantity = existingItem == null || existingItem.getSoLuong() == null
                ? 0
                : existingItem.getSoLuong();
        String error = validateProductForSale(sanPhamChiTiet, soLuong, existingQuantity);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToInvoice(hoaDon);
        }

        HoaDonChiTiet item = existingItem == null ? new HoaDonChiTiet() : existingItem;
        item.setHoaDon(hoaDon);
        item.setSanPhamChiTiet(sanPhamChiTiet);
        int newQuantity = existingQuantity + soLuong;
        item.setGia(calculateProductDiscountedUnitPrice(sanPhamChiTiet, newQuantity));
        item.setSoLuong(newQuantity);
        hoaDonChiTietRepository.save(item);
        clearCounterDeliveryInformation(hoaDon);
        autoSelectBestDiscount(hoaDon, hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
        hoaDonTotalService.updateInvoiceTotal(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Đã thêm sản phẩm vào hóa đơn.");
        return redirectToInvoice(hoaDon);
    }

    @PostMapping("/{idHoaDon}/ap-dung-ma-tot-nhat")
    public String applyBestDiscount(
            @PathVariable Integer idHoaDon,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }
        if (!canApplyDiscount(hoaDon)) {
            redirectAttributes.addFlashAttribute("error", "Khách lẻ không được áp dụng mã giảm giá khi mua tại cửa hàng.");
            return redirectToInvoice(hoaDon);
        }

        hoaDon.setTuDongChonMaGiamGia(true);
        autoSelectBestDiscount(hoaDon, hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        redirectAttributes.addFlashAttribute(
                "success",
                hoaDon.getMaGiamGia() == null
                        ? "Chưa có mã giảm giá phù hợp với hóa đơn hiện tại."
                        : "Đã tự động áp dụng mã giảm giá tốt nhất: " + hoaDon.getMaGiamGia().getMaCode() + ".");
        return redirectToInvoice(hoaDon);
    }

    @PostMapping("/{idHoaDon}/chi-tiet/{idChiTiet}/cap-nhat")
    public String updateItem(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            @RequestParam(name = "soLuong", required = false) Integer soLuong,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm trong hóa đơn.");
            return redirectToInvoice(hoaDon);
        }

        String error = validateProductForSale(item.getSanPhamChiTiet(), soLuong, 0);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToInvoice(hoaDon);
        }

        item.setGia(calculateProductDiscountedUnitPrice(item.getSanPhamChiTiet(), soLuong));
        item.setSoLuong(soLuong);
        hoaDonChiTietRepository.save(item);
        clearCounterDeliveryInformation(hoaDon);
        autoSelectBestDiscount(hoaDon, hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
        hoaDonTotalService.updateInvoiceTotal(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Cập nhật số lượng thành công.");
        return redirectToInvoice(hoaDon);
    }

    @PostMapping("/{idHoaDon}/chi-tiet/{idChiTiet}/xoa")
    public String removeItem(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm trong hóa đơn.");
            return redirectToInvoice(hoaDon);
        }

        hoaDonChiTietRepository.delete(item);
        databaseIdentityService.keepNextIdentityAfterDeletedId("hoa_don_chi_tiet", "id_hdct", idChiTiet);
        clearCounterDeliveryInformation(hoaDon);
        autoSelectBestDiscount(hoaDon, hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
        hoaDonTotalService.updateInvoiceTotal(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Đã xóa sản phẩm khỏi hóa đơn.");
        return redirectToInvoice(hoaDon);
    }

    @PostMapping("/{idHoaDon}/thanh-toan")
    @Transactional
    public String checkout(
            @PathVariable Integer idHoaDon,
            @RequestParam(name = "phuongThucThanhToan", required = false) String phuongThucThanhToan,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }

        List<HoaDonChiTiet> items = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Hóa đơn chưa có sản phẩm, chưa thể thanh toán.");
            return redirectToInvoice(hoaDon);
        }

        clearCounterDeliveryInformation(hoaDon);
        autoSelectBestDiscount(hoaDon, items);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        BigDecimal subtotal = hoaDonTotalService.calculateSubtotal(hoaDon);
        String discountError = validateDiscountForCheckout(hoaDon.getMaGiamGia(), subtotal);
        if (discountError != null) {
            redirectAttributes.addFlashAttribute("error", discountError);
            return redirectToInvoice(hoaDon);
        }

        String paymentError = validatePaymentMethod(phuongThucThanhToan);
        if (paymentError != null) {
            redirectAttributes.addFlashAttribute("error", paymentError);
            return redirectToInvoice(hoaDon);
        }
        String paymentMethod = ThanhToanOptions.normalizeMethod(phuongThucThanhToan);

        for (HoaDonChiTiet item : items) {
            String error = validateProductForSale(item.getSanPhamChiTiet(), item.getSoLuong(), 0);
            if (error != null) {
                redirectAttributes.addFlashAttribute("error", error);
                return redirectToInvoice(hoaDon);
            }
        }

        for (HoaDonChiTiet item : items) {
            SanPhamChiTiet sanPhamChiTiet = item.getSanPhamChiTiet();
            int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
            sanPhamChiTiet.setSoLuong(stock - item.getSoLuong());
            sanPhamChiTietRepository.save(sanPhamChiTiet);
            inventoryHistoryService.record(sanPhamChiTiet, "BÁN TẠI QUẦY", -item.getSoLuong());
        }

        consumeDiscountUsage(hoaDon.getMaGiamGia());
        clearCounterDeliveryInformation(hoaDon);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        hoaDon.setTrangThaiDon(COMPLETED_STATUS);
        hoaDon.setPhuongThucThanhToan(paymentMethod);
        hoaDon.setTrangThaiThanhToan(ThanhToanOptions.PAID);
        hoaDon.setMaThanhToan(buildPaymentCode(hoaDon));
        paymentSchemaInitializer.ensureSchema();
        hoaDonRepository.save(hoaDon);
        orderStatusEmailService.sendCounterOrderCompleted(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Thanh toán tại quầy thành công. Hóa đơn đã hoàn thành.");
        return redirectToInvoice(hoaDon) + "&autoPrint=true";
    }

    @PostMapping("/{idHoaDon}/huy")
    public String cancel(@PathVariable Integer idHoaDon, RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }

        hoaDon.setTrangThaiDon(CANCELLED_STATUS);
        hoaDonRepository.save(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Đã hủy hóa đơn tại quầy.");
        return "redirect:" + BASE_PATH;
    }

    private String redirectToInvoice(HoaDon hoaDon) {
        return "redirect:" + BASE_PATH + "?hoaDonId=" + hoaDon.getId();
    }

    private String validateEditableInvoice(HoaDon hoaDon) {
        if (hoaDon == null) {
            return "Không tìm thấy hóa đơn tại quầy.";
        }
        if (!hoaDon.isChoXacNhan()) {
            return "Chỉ được thao tác với hóa đơn đang chờ xác nhận tại quầy.";
        }
        return null;
    }

    private String validateCustomerAndDiscount(
            Integer idNguoiDung,
            NguoiDung customer,
            Integer idMaGiamGia,
            MaGiamGia discount,
            BigDecimal subtotal,
            boolean validateMinimumAmount) {
        if (idNguoiDung != null && customer == null) {
            return "Khách hàng không tồn tại hoặc đang bị khóa.";
        }
        if (idMaGiamGia != null && discount == null) {
            return "Mã giảm giá không tồn tại.";
        }
        if (discount != null && customer == null) {
            return "Khách lẻ không được áp dụng mã giảm giá khi mua tại cửa hàng.";
        }
        if (discount != null) {
            return validateDiscount(discount, subtotal, validateMinimumAmount);
        }
        return null;
    }

    private String validateDiscountForCheckout(MaGiamGia discount, BigDecimal subtotal) {
        if (discount == null) {
            return null;
        }
        return validateDiscount(discount, subtotal, true);
    }

    private String validatePaymentMethod(String phuongThucThanhToan) {
        if (!StringUtils.hasText(phuongThucThanhToan)) {
            return null;
        }
        if (!ThanhToanOptions.isValidMethod(phuongThucThanhToan)) {
            return "Phương thức thanh toán không hợp lệ.";
        }
        return null;
    }

    private String buildPaymentCode(HoaDon hoaDon) {
        String method = hoaDon.getPhuongThucThanhToan() == null
                ? ThanhToanOptions.CASH
                : hoaDon.getPhuongThucThanhToan();
        return "GG" + hoaDon.getId() + "-" + method;
    }

    private String validateDiscount(MaGiamGia discount, BigDecimal subtotal, boolean validateMinimumAmount) {
        if (discount.isGiamGiaSanPham()) {
            return "Mã giảm giá theo sản phẩm được áp dụng trực tiếp vào giá biến thể.";
        }
        if (!discount.isDangHoatDong()) {
            return "Mã giảm giá đã ngừng hoạt động.";
        }
        if (discount.isHetLuot()) {
            return "Mã giảm giá đã hết lượt sử dụng.";
        }
        LocalDateTime now = LocalDateTime.now();
        if (discount.getNgayBatDau() != null && discount.getNgayBatDau().isAfter(now)) {
            return "Mã giảm giá chưa đến ngày áp dụng.";
        }
        if (discount.getNgayKetThuc() != null && discount.getNgayKetThuc().isBefore(now)) {
            return "Mã giảm giá đã hết hạn.";
        }
        if (validateMinimumAmount
                && discount.getGiaTriToiThieu() != null
                && subtotal.compareTo(discount.getGiaTriToiThieu()) < 0) {
            return "Hóa đơn chưa đạt giá trị tối thiểu để dùng mã giảm giá này.";
        }
        return null;
    }

    private String validateProductForSale(SanPhamChiTiet sanPhamChiTiet, Integer quantity, int currentQuantity) {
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
        if (quantity + currentQuantity > stock) {
            return "Số lượng bán không được vượt quá tồn kho.";
        }
        return null;
    }

    private void consumeDiscountUsage(MaGiamGia discount) {
        if (discount == null) {
            return;
        }
        int used = discount.getSoLuongDaDung() == null ? 0 : discount.getSoLuongDaDung();
        discount.setSoLuongDaDung(used + 1);
        maGiamGiaRepository.save(discount);
    }

    private boolean canApplyDiscount(HoaDon hoaDon) {
        return hoaDon != null && hoaDon.getNguoiDung() != null;
    }

    private void autoSelectBestDiscount(HoaDon hoaDon, List<HoaDonChiTiet> items) {
        if (hoaDon == null || !hoaDon.isTuDongChonMaGiamGia()) {
            return;
        }
        if (!canApplyDiscount(hoaDon)) {
            hoaDon.setMaGiamGia(null);
            return;
        }

        List<MaGiamGia> invoiceDiscounts = maGiamGiaRepository
                .findAllNotExpiredByOrderByIdDesc(LocalDateTime.now()).stream()
                .filter(MaGiamGia::isGiamGiaHoaDon)
                .toList();
        Map<Integer, BigDecimal> discountAmounts = calculateDiscountAmountsById(invoiceDiscounts, items);
        MaGiamGia bestDiscount = invoiceDiscounts.stream()
                .filter(discount -> discount.getId() != null && discountAmounts.containsKey(discount.getId()))
                .max(Comparator.comparing(
                        discount -> discountAmounts.get(discount.getId()),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
        hoaDon.setMaGiamGia(bestDiscount);
    }

    private void clearCounterDeliveryInformation(HoaDon hoaDon) {
        hoaDon.setTenKhachLe(null);
        hoaDon.setEmailKhachLe(null);
        hoaDon.setSdtKhachLe(null);
        hoaDon.setSdtNguoiNhan(null);
        hoaDon.setXaGiaoHang(null);
        hoaDon.setDiaChiGiaoHang(null);
        hoaDon.setPhiVanChuyenGoc(BigDecimal.ZERO);
        hoaDon.setGiamPhiVanChuyen(BigDecimal.ZERO);
        hoaDon.setPhiVanChuyen(BigDecimal.ZERO);
        hoaDon.setPhuongThucVanChuyen(null);
        hoaDon.setDonViVanChuyen(null);
        hoaDon.setMaVanDon(null);
        hoaDon.setNgayGiaoDuKien(null);
    }

    private List<NguoiDung> findCustomers() {
        VaiTro customerRole = findOrCreateCustomerRole();
        return nguoiDungRepository.findByVaiTroOrderByIdDesc(customerRole);
    }

    private NguoiDung findCustomer(Integer idNguoiDung) {
        if (idNguoiDung == null) {
            return null;
        }
        return nguoiDungRepository.findById(idNguoiDung)
                .filter(NguoiDung::isDangHoatDong)
                .filter(nguoiDung -> nguoiDung.getVaiTro() != null
                        && CUSTOMER_ROLE.equals(normalizeRole(nguoiDung.getVaiTro().getTenVaiTro())))
                .orElse(null);
    }

    private HoaDon findHoaDon(Integer idHoaDon) {
        return idHoaDon == null ? null : hoaDonRepository.findById(idHoaDon).orElse(null);
    }

    private HoaDon findDuplicatePendingCounterInvoice(NguoiDung customer, Integer excludedInvoiceId) {
        if (customer == null) {
            return null;
        }
        return hoaDonRepository.findPendingCounterInvoicesByCustomer(WAITING_STATUS, customer).stream()
                .filter(invoice -> !Objects.equals(invoice.getId(), excludedInvoiceId))
                .findFirst()
                .orElse(null);
    }

    private HoaDonChiTiet findItem(HoaDon hoaDon, Integer idChiTiet) {
        if (hoaDon == null || idChiTiet == null) {
            return null;
        }
        return hoaDonChiTietRepository.findByIdAndHoaDon(idChiTiet, hoaDon).orElse(null);
    }

    private SanPhamChiTiet findSanPhamChiTiet(Integer idSanPhamChiTiet) {
        return idSanPhamChiTiet == null ? null : sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
    }

    private MaGiamGia findMaGiamGia(Integer idMaGiamGia) {
        return idMaGiamGia == null ? null : maGiamGiaRepository.findById(idMaGiamGia).orElse(null);
    }

    private List<SanPhamChiTiet> filterProductsForCounterSale(
            List<SanPhamChiTiet> saleVariants,
            String keyword,
            Integer idSanPham,
            Integer idKieuDang,
            Integer idMauSac,
            Integer idKichThuoc,
            BigDecimal giaTu,
            BigDecimal giaDen) {
        return saleVariants.stream()
                .filter(variant -> matchesCounterSaleKeyword(variant, keyword))
                .filter(variant -> matchesId(idSanPham,
                        variant.getSanPham() == null ? null : variant.getSanPham().getId()))
                .filter(variant -> matchesId(idKieuDang,
                        variant.getKieuDang() == null ? null : variant.getKieuDang().getId()))
                .filter(variant -> matchesId(idMauSac,
                        variant.getMauSac() == null ? null : variant.getMauSac().getId()))
                .filter(variant -> matchesId(idKichThuoc,
                        variant.getKichThuoc() == null ? null : variant.getKichThuoc().getId()))
                .filter(variant -> isPriceInRange(variant.getGiaBan(), giaTu, giaDen))
                .toList();
    }

    private boolean matchesCounterSaleKeyword(SanPhamChiTiet variant, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }

        SanPham product = variant.getSanPham();
        return containsIgnoreCase(product == null ? null : product.getTenSanPham(), keyword)
                || containsIgnoreCase(product == null || product.getDanhMuc() == null
                        ? null : product.getDanhMuc().getTenDanhMuc(), keyword)
                || containsIgnoreCase(variant.getKichThuoc() == null
                        ? null : variant.getKichThuoc().getTenKichThuoc(), keyword)
                || containsIgnoreCase(variant.getMauSac() == null
                        ? null : variant.getMauSac().getTenMau(), keyword)
                || containsIgnoreCase(variant.getKieuDang() == null
                        ? null : variant.getKieuDang().getTenKieuDang(), keyword);
    }

    private boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private boolean matchesId(Integer selectedId, Integer valueId) {
        return selectedId == null || Objects.equals(selectedId, valueId);
    }

    private boolean isPriceInRange(BigDecimal price, BigDecimal giaTu, BigDecimal giaDen) {
        return price != null
                && (giaTu == null || price.compareTo(giaTu) >= 0)
                && (giaDen == null || price.compareTo(giaDen) <= 0);
    }

    private List<SanPham> distinctSaleProducts(List<SanPhamChiTiet> saleVariants) {
        Map<Integer, SanPham> productsById = new LinkedHashMap<>();
        for (SanPhamChiTiet variant : saleVariants) {
            SanPham product = variant.getSanPham();
            if (product != null && product.getId() != null) {
                productsById.putIfAbsent(product.getId(), product);
            }
        }
        return productsById.values().stream()
                .sorted(Comparator.comparing(SanPham::getTenSanPham,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    private List<KieuDang> distinctSaleStyles(List<SanPhamChiTiet> saleVariants) {
        Map<Integer, KieuDang> stylesById = new LinkedHashMap<>();
        for (SanPhamChiTiet variant : saleVariants) {
            KieuDang style = variant.getKieuDang();
            if (style != null && style.getId() != null) {
                stylesById.putIfAbsent(style.getId(), style);
            }
        }
        return stylesById.values().stream()
                .sorted(Comparator.comparing(KieuDang::getTenKieuDang,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    private List<MauSac> distinctSaleColors(List<SanPhamChiTiet> saleVariants) {
        Map<Integer, MauSac> colorsById = new LinkedHashMap<>();
        for (SanPhamChiTiet variant : saleVariants) {
            MauSac color = variant.getMauSac();
            if (color != null && color.getId() != null) {
                colorsById.putIfAbsent(color.getId(), color);
            }
        }
        return colorsById.values().stream()
                .sorted(Comparator.comparing(MauSac::getTenMau,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    private List<KichThuoc> distinctSaleSizes(List<SanPhamChiTiet> saleVariants) {
        Map<Integer, KichThuoc> sizesById = new LinkedHashMap<>();
        for (SanPhamChiTiet variant : saleVariants) {
            KichThuoc size = variant.getKichThuoc();
            if (size != null && size.getId() != null) {
                sizesById.putIfAbsent(size.getId(), size);
            }
        }
        return sizesById.values().stream()
                .sorted(Comparator.comparing(KichThuoc::getTenKichThuoc,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    private Map<Integer, BigDecimal> calculateProductDiscountedPrices(
            List<SanPhamChiTiet> variants,
            List<MaGiamGia> productDiscounts) {
        Map<Integer, BigDecimal> discountedPrices = new HashMap<>();
        for (SanPhamChiTiet variant : variants) {
            if (variant == null || variant.getId() == null || variant.getGiaBan() == null) {
                continue;
            }
            BigDecimal discountedPrice = calculateProductDiscountedUnitPrice(variant, 1, productDiscounts);
            if (discountedPrice.compareTo(variant.getGiaBan()) < 0) {
                discountedPrices.put(variant.getId(), discountedPrice);
            }
        }
        return discountedPrices;
    }

    private Map<Integer, String> calculateProductDiscountBadges(
            List<SanPhamChiTiet> variants,
            List<MaGiamGia> productDiscounts) {
        Map<Integer, String> badges = new HashMap<>();
        for (SanPhamChiTiet variant : variants) {
            if (variant == null || variant.getId() == null || variant.getGiaBan() == null) {
                continue;
            }
            MaGiamGia bestDiscount = productDiscounts.stream()
                    .filter(discount -> isProductDiscountApplicableToVariant(discount, variant))
                    .filter(discount -> discountSelectionService.isUsable(discount, variant.getGiaBan()))
                    .max(Comparator.comparing(discount -> calculateProductUnitDiscountAmount(discount, variant.getGiaBan())))
                    .orElse(null);
            if (bestDiscount != null
                    && calculateProductUnitDiscountAmount(bestDiscount, variant.getGiaBan()).compareTo(BigDecimal.ZERO) > 0) {
                badges.put(variant.getId(), formatProductDiscountBadge(bestDiscount));
            }
        }
        return badges;
    }

    private BigDecimal productDiscountSaving(
            SanPhamChiTiet variant,
            Map<Integer, BigDecimal> discountedPrices) {
        if (variant == null || variant.getId() == null || variant.getGiaBan() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal discountedPrice = discountedPrices.get(variant.getId());
        return discountedPrice == null ? BigDecimal.ZERO
                : variant.getGiaBan().subtract(discountedPrice).max(BigDecimal.ZERO);
    }

    private String formatProductDiscountBadge(MaGiamGia discount) {
        if ("PERCENT".equalsIgnoreCase(discount.getKieuGiamGia())) {
            return "-" + discount.getGiaTriGiam().stripTrailingZeros().toPlainString() + "%";
        }
        return "-" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
                .format(discount.getGiaTriGiam()) + " đ";
    }

    private BigDecimal calculateProductDiscountedUnitPrice(SanPhamChiTiet variant, Integer quantity) {
        List<MaGiamGia> productDiscounts = maGiamGiaRepository
                .findAllNotExpiredByOrderByIdDesc(LocalDateTime.now()).stream()
                .filter(MaGiamGia::isGiamGiaSanPham)
                .toList();
        return calculateProductDiscountedUnitPrice(variant, quantity, productDiscounts);
    }

    private BigDecimal calculateProductDiscountedUnitPrice(
            SanPhamChiTiet variant,
            Integer quantity,
            List<MaGiamGia> productDiscounts) {
        if (variant == null || variant.getGiaBan() == null || variant.getGiaBan().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        int safeQuantity = quantity == null || quantity <= 0 ? 1 : quantity;
        BigDecimal subtotal = variant.getGiaBan().multiply(BigDecimal.valueOf(safeQuantity));
        BigDecimal greatestDiscount = productDiscounts.stream()
                .filter(discount -> isProductDiscountApplicableToVariant(discount, variant))
                .filter(discount -> discountSelectionService.isUsable(discount, subtotal))
                .map(discount -> calculateProductUnitDiscountAmount(discount, variant.getGiaBan()))
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        return variant.getGiaBan().subtract(greatestDiscount).max(BigDecimal.ZERO);
    }

    private boolean refreshProductDiscountedPrices(List<HoaDonChiTiet> items) {
        if (items == null || items.isEmpty()) {
            return false;
        }
        List<MaGiamGia> productDiscounts = maGiamGiaRepository
                .findAllNotExpiredByOrderByIdDesc(LocalDateTime.now()).stream()
                .filter(MaGiamGia::isGiamGiaSanPham)
                .toList();
        boolean changed = false;
        for (HoaDonChiTiet item : items) {
            if (item.getSanPhamChiTiet() == null || item.getSoLuong() == null || item.getSoLuong() <= 0) {
                continue;
            }
            BigDecimal discountedPrice = calculateProductDiscountedUnitPrice(
                    item.getSanPhamChiTiet(), item.getSoLuong(), productDiscounts);
            if (item.getGia() == null || item.getGia().compareTo(discountedPrice) != 0) {
                item.setGia(discountedPrice);
                changed = true;
            }
        }
        if (changed) {
            hoaDonChiTietRepository.saveAll(items);
        }
        return changed;
    }

    private boolean isProductDiscountApplicableToVariant(MaGiamGia discount, SanPhamChiTiet variant) {
        return discount != null && variant != null && variant.getId() != null
                && discount.isDangHoatDong() && !discount.isHetLuot()
                && discount.getSanPhamChiTiets().stream()
                .anyMatch(eligible -> variant.getId().equals(eligible.getId()));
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

    private Map<Integer, BigDecimal> calculateDiscountAmountsById(
            List<MaGiamGia> discounts,
            List<HoaDonChiTiet> invoiceItems) {
        if (discounts == null || discounts.isEmpty() || invoiceItems == null || invoiceItems.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Integer, BigDecimal> amounts = new HashMap<>();
        for (MaGiamGia discount : discounts) {
            if (discount == null || discount.getId() == null) {
                continue;
            }

            BigDecimal eligibleSubtotal = calculateEligibleSubtotal(invoiceItems, discount);
            if (!discountSelectionService.isUsable(discount, eligibleSubtotal)) {
                continue;
            }

            BigDecimal amount = discountSelectionService.calculateDiscountAmount(discount, eligibleSubtotal);
            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                amounts.put(discount.getId(), amount);
            }
        }
        return amounts;
    }

    private BigDecimal calculateEligibleSubtotal(List<HoaDonChiTiet> invoiceItems, MaGiamGia discount) {
        Set<Integer> applicableVariantIds = discount == null
                ? Set.of()
                : discount.getSanPhamChiTiets().stream()
                        .map(SanPhamChiTiet::getId)
                        .filter(Objects::nonNull)
                        .collect(java.util.stream.Collectors.toSet());

        return invoiceItems.stream()
                .filter(item -> applicableVariantIds.isEmpty()
                        || (item.getSanPhamChiTiet() != null
                        && applicableVariantIds.contains(item.getSanPhamChiTiet().getId())))
                .map(HoaDonChiTiet::getThanhTien)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void addPortalAttributes(Model model, SneakerUserDetails userDetails, Authentication authentication) {
        boolean adminView = isAdmin(userDetails, authentication);
        model.addAttribute("canManageEmployees", adminView);
        model.addAttribute("portalLabel", adminView ? "Admin" : "Nhân viên");
        model.addAttribute("dashboardUrl", adminView ? "/admin" : "/nhan-vien");
        model.addAttribute("statisticsUrl", adminView ? "/admin/thong-ke" : "/nhan-vien/thong-ke");
        model.addAttribute("chatUrl", adminView ? "/admin/chat" : "/nhan-vien/chat");
    }

    private boolean isAdmin(SneakerUserDetails userDetails, Authentication authentication) {
        if (userDetails != null && "ADMIN".equals(userDetails.getRoleCode())) {
            return true;
        }
        return authentication != null && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    private VaiTro findOrCreateCustomerRole() {
        return vaiTroRepository.findAll().stream()
                .filter(vaiTro -> CUSTOMER_ROLE.equals(normalizeRole(vaiTro.getTenVaiTro())))
                .findFirst()
                .map(vaiTro -> {
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                })
                .orElseGet(() -> {
                    VaiTro vaiTro = new VaiTro();
                    vaiTro.setTenVaiTro("KHÁCH HÀNG");
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                });
    }

    private String normalizeRole(String tenVaiTro) {
        if (tenVaiTro == null) {
            return "";
        }

        String normalizedRole = Normalizer.normalize(tenVaiTro, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String compactRole = normalizedRole.replace("_", "");

        if ("KHACHHANG".equals(compactRole) || "CUSTOMER".equals(compactRole)) {
            return CUSTOMER_ROLE;
        }
        return normalizedRole;
    }
}
