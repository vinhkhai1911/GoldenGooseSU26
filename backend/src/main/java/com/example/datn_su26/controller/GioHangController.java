package com.example.datn_su26.controller;

import com.example.datn_su26.dto.GioHangForm;
import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.GioHangRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import com.example.datn_su26.service.GioHangStockService;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
@RequestMapping("/admin/gio-hang")
public class GioHangController {

    private static final String BASE_PATH = "/admin/gio-hang";
    private static final String CUSTOMER_ROLE = "KHACH_HANG";
    private static final String ACTIVE_STATUS = "DANG_SU_DUNG";
    private static final int PAGE_SIZE = 10;
    private static final Map<String, String> STATUS_OPTIONS = new LinkedHashMap<>();

    static {
        STATUS_OPTIONS.put(ACTIVE_STATUS, "Đang sử dụng");
        STATUS_OPTIONS.put("DA_DAT_HANG", "Đã đặt hàng");
        STATUS_OPTIONS.put("HUY", "Hủy");
    }

    private final GioHangRepository gioHangRepository;
    private final GioHangChiTietRepository gioHangChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final DatabaseIdentityService databaseIdentityService;
    private final GioHangStockService gioHangStockService;

    public GioHangController(
            GioHangRepository gioHangRepository,
            GioHangChiTietRepository gioHangChiTietRepository,
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            DatabaseIdentityService databaseIdentityService,
            GioHangStockService gioHangStockService) {
        this.gioHangRepository = gioHangRepository;
        this.gioHangChiTietRepository = gioHangChiTietRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.databaseIdentityService = databaseIdentityService;
        this.gioHangStockService = gioHangStockService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<GioHang> gioHangs = StringUtils.hasText(trimmedKeyword)
                ? gioHangRepository.searchByKeyword(trimmedKeyword)
                : gioHangRepository.findAllByOrderByIdDesc();
        int totalItems = gioHangs.size();
        int totalPages = Math.max(1, (totalItems + PAGE_SIZE - 1) / PAGE_SIZE);
        int currentPage = Math.min(Math.max(page, 1), totalPages);
        int fromIndex = Math.min((currentPage - 1) * PAGE_SIZE, totalItems);
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        model.addAttribute("gioHangs", gioHangs.subList(fromIndex, toIndex));
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("statusOptions", STATUS_OPTIONS);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "admin/gio-hang/index";
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            GioHangForm form = new GioHangForm();
            form.setTrangThai(ACTIVE_STATUS);
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/them", "Thêm giỏ hàng");
        return "admin/gio-hang/form";
    }

    @PostMapping("/them")
    public String create(
            @ModelAttribute("form") GioHangForm form,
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
        String error = validate(form, khachHang, null);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/them", error);
        }

        GioHang gioHang = new GioHang();
        applyForm(gioHang, form, khachHang);
        gioHangRepository.save(gioHang);
        redirectAttributes.addFlashAttribute("success", "Thêm giỏ hàng thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        GioHang gioHang = gioHangRepository.findById(id).orElse(null);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(gioHang));
        }
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật giỏ hàng");
        return "admin/gio-hang/form";
    }

    @PostMapping("/{id}/sua")
    @Transactional
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") GioHangForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        GioHang gioHang = gioHangRepository.findById(id).orElse(null);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:" + BASE_PATH;
        }

        form.setId(id);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    BASE_PATH + "/" + id + "/sua",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng khách hàng và trạng thái.");
        }

        NguoiDung khachHang = findCustomer(form.getIdNguoiDung());
        String error = validate(form, khachHang, id);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua", error);
        }

        String stockError = validateStockStatusChange(gioHang, form.getTrangThai());
        if (stockError != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua", stockError);
        }

        boolean releasedStock = false;
        boolean reservedStock = false;
        boolean currentlyReserved = gioHangStockService.isStockReserved(gioHang);
        boolean shouldBeReserved = ACTIVE_STATUS.equals(form.getTrangThai());
        if (currentlyReserved && !shouldBeReserved) {
            releasedStock = gioHangStockService.releaseReservedCart(gioHang);
        } else if (!currentlyReserved && shouldBeReserved) {
            gioHangStockService.reserveCart(gioHang);
            reservedStock = true;
        }

        applyForm(gioHang, form, khachHang);
        gioHangRepository.save(gioHang);
        redirectAttributes.addFlashAttribute(
                "success",
                releasedStock
                        ? "Cập nhật giỏ hàng thành công và đã hoàn lại số lượng sản phẩm."
                        : reservedStock
                                ? "Cập nhật giỏ hàng thành công và đã giữ số lượng tồn kho."
                                : "Cập nhật giỏ hàng thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    @Transactional
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        GioHang gioHang = gioHangRepository.findById(id).orElse(null);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:" + BASE_PATH;
        }

        boolean restored = gioHangStockService.releaseReservedCart(gioHang);
        gioHangChiTietRepository.deleteAll(gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang));
        gioHangRepository.delete(gioHang);
        databaseIdentityService.keepNextIdentityAfterDeletedId("gio_hang", "id_gio_hang", id);
        redirectAttributes.addFlashAttribute(
                "success",
                restored
                        ? "Xóa giỏ hàng thành công và đã hoàn lại số lượng sản phẩm."
                        : "Xóa giỏ hàng thành công.");
        return "redirect:" + BASE_PATH;
    }

    private void applyForm(GioHang gioHang, GioHangForm form, NguoiDung khachHang) {
        gioHang.setNguoiDung(khachHang);
        gioHang.setTrangThai(form.getTrangThai());
    }

    private GioHangForm toForm(GioHang gioHang) {
        GioHangForm form = new GioHangForm();
        form.setId(gioHang.getId());
        form.setIdNguoiDung(gioHang.getNguoiDung() == null ? null : gioHang.getNguoiDung().getId());
        form.setTrangThai(gioHang.getTrangThai());
        return form;
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        VaiTro customerRole = findOrCreateCustomerRole();
        model.addAttribute("customers", nguoiDungRepository.findByVaiTroOrderByIdDesc(customerRole));
        model.addAttribute("statusOptions", STATUS_OPTIONS);
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
    }

    private String redirectWithFormError(
            GioHangForm form,
            RedirectAttributes redirectAttributes,
            String redirectPath,
            String message) {
        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("form", form);
        return "redirect:" + redirectPath;
    }

    private String validate(GioHangForm form, NguoiDung khachHang, Integer currentId) {
        if (khachHang == null) {
            return "Vui lòng chọn khách hàng.";
        }
        if (!Boolean.TRUE.equals(khachHang.getTrangThai())) {
            return "Khách hàng đang bị khóa, không thể tạo hoặc cập nhật giỏ hàng.";
        }
        if (!StringUtils.hasText(form.getTrangThai()) || !STATUS_OPTIONS.containsKey(form.getTrangThai())) {
            return "Trạng thái giỏ hàng không hợp lệ.";
        }

        boolean duplicatedActiveCart = currentId == null
                ? gioHangRepository.existsByNguoiDungAndTrangThaiIgnoreCase(khachHang, ACTIVE_STATUS)
                : gioHangRepository.existsByNguoiDungAndTrangThaiIgnoreCaseAndIdNot(
                        khachHang, ACTIVE_STATUS, currentId);
        if (ACTIVE_STATUS.equals(form.getTrangThai()) && duplicatedActiveCart) {
            return "Khách hàng đã có giỏ hàng đang sử dụng.";
        }
        return null;
    }

    private String validateStockStatusChange(GioHang gioHang, String newStatus) {
        if (gioHangStockService.isStockReserved(gioHang) || !ACTIVE_STATUS.equals(newStatus)) {
            return null;
        }
        return gioHangStockService.validateCanReserveCart(gioHang);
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
