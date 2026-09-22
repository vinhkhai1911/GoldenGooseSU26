package com.example.datn_su26.controller;

import com.example.datn_su26.dto.HoaDonForm;
import com.example.datn_su26.entity.ChiTietTraHang;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.LichSuTraHang;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.entity.YeuCauTraHang;
import com.example.datn_su26.repository.ChiTietTraHangRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.LichSuTraHangRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import com.example.datn_su26.repository.YeuCauTraHangRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.HoaDonTotalService;
import com.example.datn_su26.service.OrderStatusEmailService;
import com.example.datn_su26.service.ThongBaoService;
import com.example.datn_su26.util.HoaDonStatusOptions;
import com.example.datn_su26.util.HoaDonTypeOptions;
import com.example.datn_su26.util.HoanTienOptions;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/hoa-don")
public class HoaDonController {

    private static final String BASE_PATH = "/admin/hoa-don";
    private static final String CUSTOMER_ROLE = "KHACH_HANG";
    private static final int PAGE_SIZE = 10;
    private static final String DEFAULT_STATUS = HoaDonStatusOptions.DEFAULT_STATUS;
    private static final String COMPLETED_STATUS_LOCK_MESSAGE =
            "Hóa đơn tại quầy đã thanh toán hoặc đơn hàng đã hoàn thành, không thể sửa trạng thái.";

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final ChiTietTraHangRepository chiTietTraHangRepository;
    private final LichSuTraHangRepository lichSuTraHangRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final YeuCauTraHangRepository yeuCauTraHangRepository;
    private final DatabaseIdentityService databaseIdentityService;
    private final HoaDonTotalService hoaDonTotalService;
    private final HoaDonStatusService hoaDonStatusService;
    private final OrderStatusEmailService orderStatusEmailService;
    private final ThongBaoService thongBaoService;

    public HoaDonController(
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            ChiTietTraHangRepository chiTietTraHangRepository,
            LichSuTraHangRepository lichSuTraHangRepository,
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            YeuCauTraHangRepository yeuCauTraHangRepository,
            DatabaseIdentityService databaseIdentityService,
            HoaDonTotalService hoaDonTotalService,
            HoaDonStatusService hoaDonStatusService,
            OrderStatusEmailService orderStatusEmailService,
            ThongBaoService thongBaoService) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.chiTietTraHangRepository = chiTietTraHangRepository;
        this.lichSuTraHangRepository = lichSuTraHangRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.yeuCauTraHangRepository = yeuCauTraHangRepository;
        this.databaseIdentityService = databaseIdentityService;
        this.hoaDonTotalService = hoaDonTotalService;
        this.hoaDonStatusService = hoaDonStatusService;
        this.orderStatusEmailService = orderStatusEmailService;
        this.thongBaoService = thongBaoService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "loaiHoaDon", required = false) String loaiHoaDon,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        String selectedInvoiceType = HoaDonTypeOptions.normalizeFilter(loaiHoaDon);
        Integer invoiceId = parseInvoiceId(trimmedKeyword);
        List<HoaDon> hoaDons = invoiceId != null
                ? hoaDonRepository.findById(invoiceId).map(List::of).orElseGet(List::of)
                : StringUtils.hasText(trimmedKeyword)
                        ? hoaDonRepository.searchByKeyword(trimmedKeyword)
                        : hoaDonRepository.findAllByOrderByIdDesc();
        // A blank counter invoice is only a temporary sales workspace. Do not present it as a guest order.
        hoaDons = hoaDons.stream()
                .filter(hoaDon -> !hoaDon.isHoaDonNhapTaiQuayRong())
                .toList();
        hoaDons = filterByInvoiceType(hoaDons, selectedInvoiceType);
        int totalItems = hoaDons.size();
        int totalPages = Math.max(1, (totalItems + PAGE_SIZE - 1) / PAGE_SIZE);
        int currentPage = Math.min(Math.max(page, 1), totalPages);
        int fromIndex = Math.min((currentPage - 1) * PAGE_SIZE, totalItems);
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);
        List<HoaDon> pagedHoaDons = hoaDons.subList(fromIndex, toIndex);

        model.addAttribute("hoaDons", pagedHoaDons);
        model.addAttribute("latestReturnByInvoiceId", latestReturnByInvoiceId(pagedHoaDons));
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("loaiHoaDon", selectedInvoiceType);
        model.addAttribute("invoiceTypeOptions", HoaDonTypeOptions.FILTER_OPTIONS);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "admin/hoa-don/index";
    }

    private Integer parseInvoiceId(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String normalizedId = keyword.startsWith("#") ? keyword.substring(1) : keyword;
        if (!normalizedId.matches("\\d+")) {
            return null;
        }
        try {
            return Integer.valueOf(normalizedId);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Map<Integer, YeuCauTraHang> latestReturnByInvoiceId(List<HoaDon> hoaDons) {
        Set<Integer> invoiceIds = hoaDons.stream()
                .map(HoaDon::getId)
                .collect(Collectors.toSet());
        return yeuCauTraHangRepository.findAllByOrderByIdDesc().stream()
                .filter(item -> item.getHoaDon() != null)
                .filter(item -> invoiceIds.contains(item.getHoaDon().getId()))
                .collect(Collectors.toMap(
                        item -> item.getHoaDon().getId(),
                        item -> item,
                        (existing, replacement) -> existing));
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            HoaDonForm form = new HoaDonForm();
            form.setTrangThaiDon(DEFAULT_STATUS);
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/them", "Thêm hóa đơn");
        return "admin/hoa-don/form";
    }

    @PostMapping("/them")
    public String create(
            @ModelAttribute("form") HoaDonForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        form.setId(null);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    BASE_PATH + "/them",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng khách hàng và trạng thái.");
        }

        NguoiDung khachHang = findCustomer(form.getIdNguoiDung());
        MaGiamGia maGiamGia = findMaGiamGia(form.getIdMaGiamGia());
        String error = validate(form, khachHang, maGiamGia);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/them", error);
        }

        HoaDon hoaDon = new HoaDon();
        applyForm(hoaDon, form, khachHang, maGiamGia);
        hoaDon.setTongTien(BigDecimal.ZERO);
        hoaDonRepository.save(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Thêm hóa đơn thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = hoaDonRepository.findById(id).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:" + BASE_PATH;
        }
        if (isCompletedOrder(hoaDon)) {
            redirectAttributes.addFlashAttribute("error", COMPLETED_STATUS_LOCK_MESSAGE);
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(hoaDon));
        }
        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("statusOnly", true);
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật trạng thái đơn hàng");
        return "admin/hoa-don/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") HoaDonForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = hoaDonRepository.findById(id).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:" + BASE_PATH;
        }
        if (isCompletedOrder(hoaDon)) {
            redirectAttributes.addFlashAttribute("error", COMPLETED_STATUS_LOCK_MESSAGE);
            return "redirect:" + BASE_PATH;
        }

        form.setId(id);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    BASE_PATH + "/" + id + "/sua",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng trạng thái.");
        }

        String error = validateStatus(form.getTrangThaiDon());
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua", error);
        }

        boolean statusChanged = !form.getTrangThaiDon().equals(hoaDon.getTrangThaiDon());
        boolean cancelled;
        try {
            cancelled = hoaDonStatusService.updateStatus(hoaDon, form.getTrangThaiDon());
        } catch (IllegalStateException exception) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua", exception.getMessage());
        }
        thongBaoService.notifyCustomer(
                hoaDon,
                "Cập nhật đơn hàng #" + hoaDon.getId(),
                "Đơn hàng của bạn hiện ở trạng thái: " + hoaDon.getTrangThaiHienThi() + ".");
        if (statusChanged) {
            orderStatusEmailService.sendStatusUpdate(hoaDon);
        }
        redirectAttributes.addFlashAttribute(
                "success",
                cancelled
                        ? "Đã hủy đơn hàng và hoàn lại số lượng sản phẩm."
                        : "Cập nhật trạng thái đơn hàng thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = hoaDonRepository.findById(id).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:" + BASE_PATH;
        }

        try {
            boolean restored = hoaDonStatusService.deleteWithRestoredStock(hoaDon);
            databaseIdentityService.keepNextIdentityAfterDeletedId("hoa_don", "id_hoa_don", id);
            redirectAttributes.addFlashAttribute(
                    "success",
                    restored
                            ? "Xóa hóa đơn thành công và đã hoàn lại số lượng sản phẩm."
                            : "Xóa hóa đơn thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa hóa đơn vì đang có thanh toán, lịch sử hoặc dữ liệu liên quan.");
        }
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/tra-hang")
    @Transactional
    public String createReturnRequest(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = hoaDonRepository.findById(id).orElse(null);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:" + BASE_PATH;
        }
        if (!HoaDonStatusService.COMPLETED_STATUS.equals(hoaDon.getTrangThaiDon())) {
            redirectAttributes.addFlashAttribute("error", "Chỉ tạo yêu cầu trả hàng cho đơn khách đã nhận hàng.");
            return "redirect:" + BASE_PATH;
        }

        YeuCauTraHang existing = yeuCauTraHangRepository.findByHoaDonOrderByIdDesc(hoaDon).stream()
                .filter(item -> !YeuCauTraHang.DA_HUY.equals(item.getTrangThai()))
                .filter(item -> !YeuCauTraHang.TU_CHOI.equals(item.getTrangThai()))
                .filter(item -> !YeuCauTraHang.DA_HOAN_TIEN.equals(item.getTrangThai()))
                .findFirst()
                .orElse(null);
        if (existing != null) {
            redirectAttributes.addFlashAttribute("success", "Đơn hàng đã có yêu cầu trả hàng đang được xử lý.");
            return "redirect:/admin/tra-hang/" + existing.getId();
        }

        List<HoaDonChiTiet> orderItems = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        if (orderItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Hóa đơn chưa có sản phẩm để tạo yêu cầu trả hàng.");
            return "redirect:" + BASE_PATH;
        }

        YeuCauTraHang request = new YeuCauTraHang();
        request.setMaYeuCau("TH-AD" + System.currentTimeMillis());
        request.setHoaDon(hoaDon);
        request.setNguoiDung(hoaDon.getNguoiDung());
        request.setLyDo("Khách trả hàng tại cửa hàng");
        request.setGhiChu("Yêu cầu trả hàng được tạo bởi quản trị viên.");
        request.setTrangThai(YeuCauTraHang.CHO_XAC_NHAN);
        request.setPhuongThucHoan(HoanTienOptions.CASH);
        request.setSoTienHoan(orderItems.stream()
                .map(HoaDonChiTiet::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        YeuCauTraHang savedRequest = yeuCauTraHangRepository.save(request);

        for (HoaDonChiTiet orderItem : orderItems) {
            if (orderItem.getSoLuong() == null || orderItem.getSoLuong() <= 0) {
                continue;
            }
            ChiTietTraHang returnItem = new ChiTietTraHang();
            returnItem.setYeuCauTraHang(savedRequest);
            returnItem.setHoaDonChiTiet(orderItem);
            returnItem.setSoLuong(orderItem.getSoLuong());
            returnItem.setSoTienHoan(orderItem.getThanhTien());
            returnItem.setNhapLaiKho(true);
            chiTietTraHangRepository.save(returnItem);
        }

        LichSuTraHang history = new LichSuTraHang();
        history.setYeuCauTraHang(savedRequest);
        history.setTrangThai(YeuCauTraHang.CHO_XAC_NHAN);
        history.setNoiDung("Quản trị viên tạo yêu cầu trả hàng cho đơn #" + hoaDon.getId() + ".");
        lichSuTraHangRepository.save(history);
        redirectAttributes.addFlashAttribute("success", "Đã chuyển đơn hàng sang yêu cầu trả hàng.");
        return "redirect:/admin/tra-hang/" + savedRequest.getId();
    }

    private void applyForm(HoaDon hoaDon, HoaDonForm form, NguoiDung khachHang, MaGiamGia maGiamGia) {
        hoaDon.setNguoiDung(khachHang);
        hoaDon.setMaGiamGia(maGiamGia);
        hoaDon.setTrangThaiDon(form.getTrangThaiDon());
    }

    private List<HoaDon> filterByInvoiceType(List<HoaDon> hoaDons, String invoiceType) {
        if (HoaDonTypeOptions.isCounter(invoiceType)) {
            return hoaDons.stream()
                    .filter(hoaDon -> !hoaDon.isMuaOnline())
                    .toList();
        }
        if (HoaDonTypeOptions.isOnline(invoiceType)) {
            return hoaDons.stream()
                    .filter(HoaDon::isMuaOnline)
                    .toList();
        }
        return hoaDons;
    }

    private HoaDonForm toForm(HoaDon hoaDon) {
        HoaDonForm form = new HoaDonForm();
        form.setId(hoaDon.getId());
        form.setIdNguoiDung(hoaDon.getNguoiDung() == null ? null : hoaDon.getNguoiDung().getId());
        form.setIdMaGiamGia(hoaDon.getMaGiamGia() == null ? null : hoaDon.getMaGiamGia().getId());
        form.setTrangThaiDon(hoaDon.getTrangThaiDon());
        return form;
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        VaiTro customerRole = findOrCreateCustomerRole();
        model.addAttribute("customers", nguoiDungRepository.findByVaiTroOrderByIdDesc(customerRole));
        model.addAttribute("maGiamGias", maGiamGiaRepository.findAllNotExpiredByOrderByIdDesc(LocalDateTime.now()));
        boolean statusOnly = Boolean.TRUE.equals(model.getAttribute("statusOnly"));
        if (statusOnly) {
            HoaDon hoaDon = model.getAttribute("hoaDon") instanceof HoaDon currentHoaDon ? currentHoaDon : null;
            boolean canShip = hoaDonStatusService.canShip(hoaDon);
            model.addAttribute("canShipOrder", canShip);
            model.addAttribute("shippingBlockedMessage", HoaDonStatusService.SHIPPING_STOCK_BLOCK_MESSAGE);
            model.addAttribute("statusOptions", HoaDonStatusOptions.managementOptions(canShip));
        } else {
            model.addAttribute("statusOptions", HoaDonStatusOptions.CREATE_OPTIONS);
        }
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
        if (!model.containsAttribute("statusOnly")) {
            model.addAttribute("statusOnly", false);
        }
    }

    private String redirectWithFormError(
            HoaDonForm form,
            RedirectAttributes redirectAttributes,
            String redirectPath,
            String message) {
        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("form", form);
        return "redirect:" + redirectPath;
    }

    private String validate(HoaDonForm form, NguoiDung khachHang, MaGiamGia maGiamGia) {
        if (khachHang == null) {
            return "Vui lòng chọn khách hàng.";
        }
        if (!Boolean.TRUE.equals(khachHang.getTrangThai())) {
            return "Khách hàng đang bị khóa, không thể tạo hoặc cập nhật hóa đơn.";
        }
        String statusError = validateCreateStatus(form.getTrangThaiDon());
        if (statusError != null) {
            return statusError;
        }
        if (form.getIdMaGiamGia() != null && maGiamGia == null) {
            return "Mã giảm giá không tồn tại.";
        }
        if (maGiamGia != null) {
            String discountError = validateMaGiamGia(maGiamGia);
            if (discountError != null) {
                return discountError;
            }
        }
        return null;
    }

    private String validateStatus(String trangThaiDon) {
        if (!HoaDonStatusOptions.isManagementStatus(trangThaiDon)) {
            return "Trạng thái hóa đơn không hợp lệ.";
        }
        return null;
    }

    private boolean isCompletedOrder(HoaDon hoaDon) {
        return hoaDon != null && (hoaDon.isTaiQuayDaThanhToan()
                || HoaDonStatusService.COMPLETED_STATUS.equals(hoaDon.getTrangThaiDon())
                || HoaDonStatusService.REFUNDED_STATUS.equals(hoaDon.getTrangThaiDon()));
    }

    private String validateCreateStatus(String trangThaiDon) {
        if (!HoaDonStatusOptions.isCreateStatus(trangThaiDon)) {
            return "Trạng thái hóa đơn không hợp lệ.";
        }
        return null;
    }

    private String validateMaGiamGia(MaGiamGia maGiamGia) {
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
        return null;
    }

    private NguoiDung findCustomer(Integer idNguoiDung) {
        if (idNguoiDung == null) {
            return null;
        }
        return nguoiDungRepository.findById(idNguoiDung)
                .filter(nguoiDung -> nguoiDung.getVaiTro() != null
                        && CUSTOMER_ROLE.equals(normalizeRole(nguoiDung.getVaiTro().getTenVaiTro())))
                .orElse(null);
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
