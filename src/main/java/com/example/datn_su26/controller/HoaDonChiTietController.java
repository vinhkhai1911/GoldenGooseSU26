package com.example.datn_su26.controller;

import com.example.datn_su26.dto.HoaDonChiTietForm;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.HoaDonTotalService;
import com.example.datn_su26.util.HoaDonStatusOptions;
import java.math.BigDecimal;
import java.util.List;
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
@RequestMapping("/admin/hoa-don/{idHoaDon}/chi-tiet")
public class HoaDonChiTietController {

    private static final String COMPLETED_STATUS_LOCK_MESSAGE =
            "Đơn hàng đã hoàn thành sau khi khách xác nhận nhận hàng, admin không thể sửa trạng thái nữa.";

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final DatabaseIdentityService databaseIdentityService;
    private final HoaDonTotalService hoaDonTotalService;
    private final HoaDonStatusService hoaDonStatusService;

    public HoaDonChiTietController(
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            DatabaseIdentityService databaseIdentityService,
            HoaDonTotalService hoaDonTotalService,
            HoaDonStatusService hoaDonStatusService) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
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
            @PathVariable Integer idHoaDon,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }

        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<HoaDonChiTiet> items = StringUtils.hasText(trimmedKeyword)
                ? hoaDonChiTietRepository.searchByHoaDonAndKeyword(hoaDon, trimmedKeyword)
                : hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);

        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("items", items);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("statusOptions", HoaDonStatusOptions.MANAGEMENT_OPTIONS);
        model.addAttribute("canUpdateStatus", !isCompletedOrder(hoaDon));
        return "admin/hoa-don/chi-tiet/index";
    }

    @PostMapping("/trang-thai")
    public String updateStatus(
            @PathVariable Integer idHoaDon,
            @RequestParam(name = "trangThaiDon", required = false) String trangThaiDon,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }
        if (isCompletedOrder(hoaDon)) {
            redirectAttributes.addFlashAttribute("error", COMPLETED_STATUS_LOCK_MESSAGE);
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }
        if (!HoaDonStatusOptions.isManagementStatus(trangThaiDon)) {
            redirectAttributes.addFlashAttribute("error", "Trạng thái hóa đơn không hợp lệ.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        boolean cancelled;
        try {
            cancelled = hoaDonStatusService.updateStatus(hoaDon, trangThaiDon);
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }
        redirectAttributes.addFlashAttribute(
                "success",
                cancelled
                        ? "Đã hủy đơn hàng và hoàn lại số lượng sản phẩm."
                        : "Cập nhật trạng thái đơn hàng thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    private boolean isCompletedOrder(HoaDon hoaDon) {
        return hoaDon != null && HoaDonStatusService.COMPLETED_STATUS.equals(hoaDon.getTrangThaiDon());
    }

    @GetMapping("/them")
    public String createForm(
            @PathVariable Integer idHoaDon,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new HoaDonChiTietForm());
        }
        addFormAttributes(model, hoaDon, "/admin/hoa-don/" + idHoaDon + "/chi-tiet/them", "Thêm chi tiết hóa đơn");
        return "admin/hoa-don/chi-tiet/form";
    }

    @PostMapping("/them")
    @Transactional
    public String create(
            @PathVariable Integer idHoaDon,
            @ModelAttribute("form") HoaDonChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/hoa-don/" + idHoaDon + "/chi-tiet/them",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng sản phẩm và số lượng.");
        }

        SanPhamChiTiet sanPhamChiTiet = findSanPhamChiTiet(form.getIdSanPhamChiTiet());
        String error = validate(form, hoaDon, sanPhamChiTiet, null);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, "/admin/hoa-don/" + idHoaDon + "/chi-tiet/them", error);
        }

        HoaDonChiTiet item = new HoaDonChiTiet();
        applyForm(item, hoaDon, sanPhamChiTiet, form);
        reserveStock(sanPhamChiTiet, form.getSoLuong());
        hoaDonChiTietRepository.save(item);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Thêm chi tiết hóa đơn thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    @GetMapping("/{idChiTiet}/sua")
    public String updateForm(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết hóa đơn.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(item));
        }
        addFormAttributes(
                model,
                hoaDon,
                "/admin/hoa-don/" + idHoaDon + "/chi-tiet/" + idChiTiet + "/sua",
                "Cập nhật chi tiết hóa đơn");
        return "admin/hoa-don/chi-tiet/form";
    }

    @PostMapping("/{idChiTiet}/sua")
    @Transactional
    public String update(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            @ModelAttribute("form") HoaDonChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết hóa đơn.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        form.setId(idChiTiet);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/hoa-don/" + idHoaDon + "/chi-tiet/" + idChiTiet + "/sua",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng sản phẩm và số lượng.");
        }

        SanPhamChiTiet sanPhamChiTiet = findSanPhamChiTiet(form.getIdSanPhamChiTiet());
        String error = validate(form, hoaDon, sanPhamChiTiet, item);
        if (error != null) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/hoa-don/" + idHoaDon + "/chi-tiet/" + idChiTiet + "/sua",
                    error);
        }

        releaseStock(item.getSanPhamChiTiet(), item.getSoLuong());
        applyForm(item, hoaDon, sanPhamChiTiet, form);
        reserveStock(sanPhamChiTiet, form.getSoLuong());
        hoaDonChiTietRepository.save(item);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Cập nhật chi tiết hóa đơn thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    @PostMapping("/{idChiTiet}/xoa")
    @Transactional
    public String delete(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }
        if (!hoaDon.isChoXacNhan()) {
            redirectAttributes.addFlashAttribute("error", "Chỉ được chỉnh sửa chi tiết của hóa đơn chờ xác nhận.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết hóa đơn.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        releaseStock(item.getSanPhamChiTiet(), item.getSoLuong());
        hoaDonChiTietRepository.delete(item);
        databaseIdentityService.keepNextIdentityAfterDeletedId("hoa_don_chi_tiet", "id_hdct", idChiTiet);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Xóa chi tiết hóa đơn thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    private void applyForm(
            HoaDonChiTiet item,
            HoaDon hoaDon,
            SanPhamChiTiet sanPhamChiTiet,
            HoaDonChiTietForm form) {
        item.setHoaDon(hoaDon);
        item.setSanPhamChiTiet(sanPhamChiTiet);
        item.setSoLuong(form.getSoLuong());
        item.setGia(sanPhamChiTiet.getGiaBan());
    }

    private HoaDonChiTietForm toForm(HoaDonChiTiet item) {
        HoaDonChiTietForm form = new HoaDonChiTietForm();
        form.setId(item.getId());
        form.setIdSanPhamChiTiet(item.getSanPhamChiTiet() == null ? null : item.getSanPhamChiTiet().getId());
        form.setSoLuong(item.getSoLuong());
        return form;
    }

    private void addFormAttributes(Model model, HoaDon hoaDon, String formAction, String pageTitle) {
        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("sanPhamChiTiets", sanPhamChiTietRepository.findAllByOrderByIdDesc());
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
    }

    private String redirectWithFormError(
            HoaDonChiTietForm form,
            RedirectAttributes redirectAttributes,
            String redirectPath,
            String message) {
        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("form", form);
        return "redirect:" + redirectPath;
    }

    private String validate(
            HoaDonChiTietForm form,
            HoaDon hoaDon,
            SanPhamChiTiet sanPhamChiTiet,
            HoaDonChiTiet currentItem) {
        if (!hoaDon.isChoXacNhan()) {
            return "Chỉ được chỉnh sửa chi tiết của hóa đơn chờ xác nhận.";
        }
        if (sanPhamChiTiet == null) {
            return "Vui lòng chọn sản phẩm.";
        }
        if (!sanPhamChiTiet.isDangHoatDong()) {
            return "Sản phẩm chi tiết đã ngừng hoạt động.";
        }
        if (sanPhamChiTiet.getSanPham() == null || !sanPhamChiTiet.getSanPham().isDangHoatDong()) {
            return "Sản phẩm đã ngừng hoạt động.";
        }
        if (sanPhamChiTiet.getGiaBan() == null || sanPhamChiTiet.getGiaBan().compareTo(BigDecimal.ZERO) <= 0) {
            return "Sản phẩm chưa có giá bán hợp lệ.";
        }
        if (form.getSoLuong() == null) {
            return "Số lượng không được để trống.";
        }
        if (form.getSoLuong() <= 0) {
            return "Số lượng phải lớn hơn 0.";
        }
        int tonKho = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        int currentQuantity = getCurrentReservedQuantity(currentItem, sanPhamChiTiet);
        if (form.getSoLuong() > tonKho + currentQuantity) {
            return "Số lượng hóa đơn không được vượt quá tồn kho.";
        }

        Integer currentId = currentItem == null ? null : currentItem.getId();
        boolean duplicated = currentId == null
                ? hoaDonChiTietRepository.existsByHoaDonAndSanPhamChiTiet(hoaDon, sanPhamChiTiet)
                : hoaDonChiTietRepository.existsByHoaDonAndSanPhamChiTietAndIdNot(
                        hoaDon, sanPhamChiTiet, currentId);
        if (duplicated) {
            return "Sản phẩm này đã có trong hóa đơn.";
        }
        return null;
    }

    private int getCurrentReservedQuantity(HoaDonChiTiet currentItem, SanPhamChiTiet sanPhamChiTiet) {
        if (currentItem == null
                || currentItem.getSanPhamChiTiet() == null
                || currentItem.getSanPhamChiTiet().getId() == null
                || sanPhamChiTiet == null
                || !currentItem.getSanPhamChiTiet().getId().equals(sanPhamChiTiet.getId())) {
            return 0;
        }
        return currentItem.getSoLuong() == null ? 0 : currentItem.getSoLuong();
    }

    private void reserveStock(SanPhamChiTiet sanPhamChiTiet, Integer quantity) {
        if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
            return;
        }

        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        sanPhamChiTiet.setSoLuong(stock - quantity);
        sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    private void releaseStock(SanPhamChiTiet sanPhamChiTiet, Integer quantity) {
        if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
            return;
        }

        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        sanPhamChiTiet.setSoLuong(stock + quantity);
        sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    private HoaDon findHoaDon(Integer idHoaDon) {
        return idHoaDon == null ? null : hoaDonRepository.findById(idHoaDon).orElse(null);
    }

    private HoaDonChiTiet findItem(HoaDon hoaDon, Integer idChiTiet) {
        return idChiTiet == null ? null : hoaDonChiTietRepository.findByIdAndHoaDon(idChiTiet, hoaDon).orElse(null);
    }

    private SanPhamChiTiet findSanPhamChiTiet(Integer idSanPhamChiTiet) {
        return idSanPhamChiTiet == null ? null : sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
    }
}
