package com.example.datn_su26.controller;

import com.example.datn_su26.dto.HoaDonForm;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.HoaDonTotalService;
import com.example.datn_su26.util.HoaDonStatusOptions;
import com.example.datn_su26.util.HoaDonTypeOptions;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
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
    private static final String DEFAULT_STATUS = HoaDonStatusOptions.DEFAULT_STATUS;
    private static final String COMPLETED_STATUS_LOCK_MESSAGE =
            "Đơn hàng đã hoàn thành sau khi khách xác nhận nhận hàng, admin không thể sửa trạng thái nữa.";

    private final HoaDonRepository hoaDonRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final MaGiamGiaRepository maGiamGiaRepository;
    private final DatabaseIdentityService databaseIdentityService;
    private final HoaDonTotalService hoaDonTotalService;
    private final HoaDonStatusService hoaDonStatusService;

    public HoaDonController(
            HoaDonRepository hoaDonRepository,
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            MaGiamGiaRepository maGiamGiaRepository,
            DatabaseIdentityService databaseIdentityService,
            HoaDonTotalService hoaDonTotalService,
            HoaDonStatusService hoaDonStatusService) {
        this.hoaDonRepository = hoaDonRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.databaseIdentityService = databaseIdentityService;
        this.hoaDonTotalService = hoaDonTotalService;
        this.hoaDonStatusService = hoaDonStatusService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "loaiHoaDon", required = false) String loaiHoaDon,
            Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        String selectedInvoiceType = HoaDonTypeOptions.normalizeFilter(loaiHoaDon);
        List<HoaDon> hoaDons = StringUtils.hasText(trimmedKeyword)
                ? hoaDonRepository.searchByKeyword(trimmedKeyword)
                : hoaDonRepository.findAllByOrderByIdDesc();
        hoaDons = filterByInvoiceType(hoaDons, selectedInvoiceType);

        model.addAttribute("hoaDons", hoaDons);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("loaiHoaDon", selectedInvoiceType);
        model.addAttribute("invoiceTypeOptions", HoaDonTypeOptions.FILTER_OPTIONS);
        return "admin/hoa-don/index";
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

        boolean cancelled;
        try {
            cancelled = hoaDonStatusService.updateStatus(hoaDon, form.getTrangThaiDon());
        } catch (IllegalStateException exception) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua", exception.getMessage());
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
        model.addAttribute("maGiamGias", maGiamGiaRepository.findAllByOrderByIdDesc());
        boolean statusOnly = Boolean.TRUE.equals(model.getAttribute("statusOnly"));
        model.addAttribute("statusOptions",
                statusOnly ? HoaDonStatusOptions.MANAGEMENT_OPTIONS : HoaDonStatusOptions.CREATE_OPTIONS);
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
        return hoaDon != null && HoaDonStatusService.COMPLETED_STATUS.equals(hoaDon.getTrangThaiDon());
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
