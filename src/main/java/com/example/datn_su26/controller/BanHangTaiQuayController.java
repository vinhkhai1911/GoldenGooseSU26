package com.example.datn_su26.controller;

import com.example.datn_su26.config.PaymentSchemaInitializer;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.MaGiamGia;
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
import com.example.datn_su26.util.ThanhToanOptions;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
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
    private static final String COMPLETED_STATUS = "HOAN_THANH";
    private static final String CANCELLED_STATUS = "HUY";

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final HoaDonTotalService hoaDonTotalService;
    private final DatabaseIdentityService databaseIdentityService;
    private final DiscountSelectionService discountSelectionService;
    private final PaymentSchemaInitializer paymentSchemaInitializer;

    public BanHangTaiQuayController(
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            HoaDonTotalService hoaDonTotalService,
            DatabaseIdentityService databaseIdentityService,
            DiscountSelectionService discountSelectionService,
            PaymentSchemaInitializer paymentSchemaInitializer) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.hoaDonTotalService = hoaDonTotalService;
        this.databaseIdentityService = databaseIdentityService;
        this.discountSelectionService = discountSelectionService;
        this.paymentSchemaInitializer = paymentSchemaInitializer;
    }

    @GetMapping
    public String index(
            @RequestParam(name = "hoaDonId", required = false) Integer hoaDonId,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(hoaDonId);
        if (hoaDonId != null && hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn tại quầy.");
            return "redirect:" + BASE_PATH;
        }

        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<SanPhamChiTiet> products = StringUtils.hasText(trimmedKeyword)
                ? sanPhamChiTietRepository.searchActiveForSale(trimmedKeyword)
                : sanPhamChiTietRepository.findActiveForSale();
        List<HoaDonChiTiet> items = hoaDon == null
                ? Collections.emptyList()
                : hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        BigDecimal subtotal = hoaDon == null ? BigDecimal.ZERO : hoaDonTotalService.calculateSubtotal(hoaDon);
        BigDecimal discountAmount = hoaDon == null || !canApplyDiscount(hoaDon)
                ? BigDecimal.ZERO
                : hoaDonTotalService.calculateDiscountAmount(hoaDon.getMaGiamGia(), subtotal);
        MaGiamGia bestDiscount = canApplyDiscount(hoaDon)
                ? discountSelectionService.findBestDiscount(subtotal).orElse(null)
                : null;
        BigDecimal bestDiscountAmount = bestDiscount == null
                ? BigDecimal.ZERO
                : discountSelectionService.calculateDiscountAmount(bestDiscount, subtotal);

        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("items", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discountAmount", discountAmount);
        model.addAttribute("bestDiscount", bestDiscount);
        model.addAttribute("bestDiscountAmount", bestDiscountAmount);
        model.addAttribute("products", products);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("customers", findCustomers());
        model.addAttribute("maGiamGias", maGiamGiaRepository.findAllByOrderByIdDesc());
        model.addAttribute("paymentMethods", ThanhToanOptions.METHODS);
        model.addAttribute("activeInvoice", hoaDon != null && hoaDon.isChoXacNhan());
        return "nhan-vien/ban-hang-tai-quay/index";
    }

    @PostMapping("/hoa-don")
    public String createInvoice(
            @RequestParam(name = "idNguoiDung", required = false) Integer idNguoiDung,
            @RequestParam(name = "idMaGiamGia", required = false) Integer idMaGiamGia,
            RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(idNguoiDung);
        MaGiamGia discount = findMaGiamGia(idMaGiamGia);
        String error = validateCustomerAndDiscount(idNguoiDung, customer, idMaGiamGia, discount, BigDecimal.ZERO, false);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:" + BASE_PATH;
        }

        HoaDon hoaDon = new HoaDon();
        hoaDon.setNguoiDung(customer);
        hoaDon.setMaGiamGia(discount);
        hoaDon.setTrangThaiDon(WAITING_STATUS);
        hoaDon.setTongTien(BigDecimal.ZERO);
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
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        String statusError = validateEditableInvoice(hoaDon);
        if (statusError != null) {
            redirectAttributes.addFlashAttribute("error", statusError);
            return "redirect:" + BASE_PATH;
        }

        BigDecimal subtotal = hoaDonTotalService.calculateSubtotal(hoaDon);
        NguoiDung customer = findCustomer(idNguoiDung);
        MaGiamGia discount = findMaGiamGia(idMaGiamGia);
        String error = validateCustomerAndDiscount(idNguoiDung, customer, idMaGiamGia, discount, subtotal, true);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return redirectToInvoice(hoaDon);
        }

        hoaDon.setNguoiDung(customer);
        hoaDon.setMaGiamGia(discount);
        hoaDonRepository.save(hoaDon);
        applyBestDiscountAndUpdateTotal(hoaDon);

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
        item.setGia(sanPhamChiTiet.getGiaBan());
        item.setSoLuong(existingQuantity + soLuong);
        hoaDonChiTietRepository.save(item);
        applyBestDiscountAndUpdateTotal(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Đã thêm sản phẩm vào hóa đơn.");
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

        item.setSoLuong(soLuong);
        hoaDonChiTietRepository.save(item);
        applyBestDiscountAndUpdateTotal(hoaDon);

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
        applyBestDiscountAndUpdateTotal(hoaDon);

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

        applyBestDiscountAndUpdateTotal(hoaDon);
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
        }

        consumeDiscountUsage(hoaDon.getMaGiamGia());
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        hoaDon.setTrangThaiDon(COMPLETED_STATUS);
        hoaDon.setPhuongThucThanhToan(paymentMethod);
        hoaDon.setTrangThaiThanhToan(ThanhToanOptions.PAID);
        hoaDon.setMaThanhToan(buildPaymentCode(hoaDon));
        paymentSchemaInitializer.ensureSchema();
        hoaDonRepository.save(hoaDon);

        redirectAttributes.addFlashAttribute("success", "Thanh toán tại quầy thành công. Hóa đơn đã hoàn thành.");
        return redirectToInvoice(hoaDon);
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
        return redirectToInvoice(hoaDon);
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

    private void applyBestDiscountAndUpdateTotal(HoaDon hoaDon) {
        BigDecimal subtotal = hoaDonTotalService.calculateSubtotal(hoaDon);
        MaGiamGia bestDiscount = canApplyDiscount(hoaDon)
                ? discountSelectionService.findBestDiscount(subtotal).orElse(null)
                : null;
        hoaDon.setMaGiamGia(bestDiscount);
        hoaDonRepository.save(hoaDon);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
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
        if (customer == null && idMaGiamGia != null) {
            return "Khách lẻ không được áp dụng mã giảm giá khi mua tại cửa hàng.";
        }
        if (idMaGiamGia != null && discount == null) {
            return "Mã giảm giá không tồn tại.";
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

    private String validateDiscount(MaGiamGia discount, BigDecimal subtotal, boolean validateMinimumAmount) {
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
