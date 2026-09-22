package com.example.datn_su26.controller;

import com.example.datn_su26.dto.DotGiamGiaForm;
import com.example.datn_su26.entity.DotGiamGia;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.DotGiamGiaRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.service.CampaignEmailService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/dot-giam-gia")
public class DotGiamGiaController {

    private static final String BASE_PATH = "/admin/dot-giam-gia";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final CampaignEmailService campaignEmailService;

    public DotGiamGiaController(DotGiamGiaRepository dotGiamGiaRepository, SanPhamRepository sanPhamRepository,
                                SanPhamChiTietRepository sanPhamChiTietRepository,
                                CampaignEmailService campaignEmailService) {
        this.dotGiamGiaRepository = dotGiamGiaRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.campaignEmailService = campaignEmailService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String ngayBatDau,
            @RequestParam(required = false) String ngayKetThuc,
            @RequestParam(required = false) String hinhThuc,
            @RequestParam(required = false) String trangThai,
            Model model) {
        String search = StringUtils.trimWhitespace(keyword);
        LocalDate from = parseDate(ngayBatDau);
        LocalDate to = parseDate(ngayKetThuc);
        List<DotGiamGia> campaigns = dotGiamGiaRepository.findAllByOrderByIdDesc().stream()
                .filter(item -> matchesKeyword(item, search))
                .filter(item -> !StringUtils.hasText(hinhThuc) || hinhThuc.equalsIgnoreCase(item.getKieuGiamGia()))
                .filter(item -> from == null || (item.getNgayBatDau() != null
                        && !item.getNgayBatDau().toLocalDate().isBefore(from)))
                .filter(item -> to == null || (item.getNgayKetThuc() != null
                        && !item.getNgayKetThuc().toLocalDate().isAfter(to)))
                .filter(item -> !StringUtils.hasText(trangThai) || trangThai.equals(statusKey(item)))
                .toList();
        model.addAttribute("dotGiamGias", campaigns);
        model.addAttribute("keyword", search);
        model.addAttribute("ngayBatDau", ngayBatDau);
        model.addAttribute("ngayKetThuc", ngayKetThuc);
        model.addAttribute("hinhThuc", hinhThuc);
        model.addAttribute("trangThai", trangThai);
        return "admin/dot-giam-gia/index";
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new DotGiamGiaForm());
        }
        addFormAttributes(model, false, null);
        return "admin/dot-giam-gia/form";
    }

    @PostMapping("/them")
    public String create(@ModelAttribute("form") DotGiamGiaForm form, RedirectAttributes redirectAttributes) {
        String error = validate(form, null);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/them";
        }

        DotGiamGia campaign = new DotGiamGia();
        applyForm(campaign, form);
        DotGiamGia savedCampaign = dotGiamGiaRepository.save(campaign);
        CampaignEmailService.CampaignDeliveryResult delivery = campaignEmailService.sendCampaignCreated(savedCampaign);
        String message = "Tạo đợt giảm giá thành công. Đã gửi thông báo đến "
                + delivery.notificationCount() + " khách hàng có tài khoản.";
        if (delivery.emailCount() > 0) {
            message += " Đã gửi thêm email đến " + delivery.emailCount() + " khách hàng.";
        }
        redirectAttributes.addFlashAttribute("success", message);
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        DotGiamGia campaign = dotGiamGiaRepository.findById(id).orElse(null);
        if (campaign == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đợt giảm giá cần sửa.");
            return "redirect:" + BASE_PATH;
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(campaign));
        }
        addFormAttributes(model, true, id);
        return "admin/dot-giam-gia/form";
    }

    @PostMapping("/{id}/sua")
    public String update(@PathVariable Integer id, @ModelAttribute("form") DotGiamGiaForm form,
                         RedirectAttributes redirectAttributes) {
        DotGiamGia campaign = dotGiamGiaRepository.findById(id).orElse(null);
        if (campaign == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đợt giảm giá cần cập nhật.");
            return "redirect:" + BASE_PATH;
        }
        String error = validate(form, id);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/" + id + "/sua";
        }
        applyForm(campaign, form);
        dotGiamGiaRepository.save(campaign);
        redirectAttributes.addFlashAttribute("success", "Cập nhật đợt giảm giá thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    @Transactional
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        DotGiamGia campaign = dotGiamGiaRepository.findById(id).orElse(null);
        if (campaign == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đợt giảm giá cần xóa.");
            return "redirect:" + BASE_PATH;
        }
        campaign.getSanPhams().clear();
        campaign.getSanPhamChiTiets().clear();
        dotGiamGiaRepository.saveAndFlush(campaign);
        dotGiamGiaRepository.delete(campaign);
        dotGiamGiaRepository.flush();
        redirectAttributes.addFlashAttribute("success", "Đã xóa đợt giảm giá.");
        return "redirect:" + BASE_PATH;
    }

    private void addFormAttributes(Model model, boolean editing, Integer campaignId) {
        model.addAttribute("sanPhams", sanPhamRepository.findAllByOrderByIdDesc().stream()
                .filter(SanPham::isDangHoatDong)
                .toList());
        model.addAttribute("sanPhamChiTiets", sanPhamChiTietRepository.findAllByOrderByIdDesc().stream()
                .filter(SanPhamChiTiet::isDangHoatDong)
                .filter(variant -> variant.getSanPham() != null && variant.getSanPham().isDangHoatDong())
                .toList());
        model.addAttribute("editing", editing);
        model.addAttribute("campaignId", campaignId);
    }

    private void applyForm(DotGiamGia campaign, DotGiamGiaForm form) {
        campaign.setMaDot(form.getMaDot().trim().toUpperCase(Locale.ROOT));
        campaign.setTenDot(form.getTenDot().trim());
        campaign.setKieuGiamGia(form.getKieuGiamGia());
        campaign.setGiaTriGiam(form.getGiaTriGiam());
        campaign.setNgayBatDau(parseDateTime(form.getNgayBatDau()));
        campaign.setNgayKetThuc(parseDateTime(form.getNgayKetThuc()));
        campaign.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        Set<SanPham> sanPhams = new LinkedHashSet<>();
        if (form.getIdSanPhams() != null) {
            for (Integer productId : form.getIdSanPhams()) {
                sanPhamRepository.findById(productId)
                        .filter(SanPham::isDangHoatDong)
                        .ifPresent(sanPhams::add);
            }
        }
        campaign.setSanPhams(sanPhams);
        Set<SanPhamChiTiet> variants = new LinkedHashSet<>();
        if (form.getIdSanPhamChiTiets() != null) {
            for (Integer variantId : form.getIdSanPhamChiTiets()) {
                sanPhamChiTietRepository.findById(variantId)
                        .filter(SanPhamChiTiet::isDangHoatDong)
                        .filter(variant -> variant.getSanPham() != null && sanPhams.contains(variant.getSanPham()))
                        .ifPresent(variants::add);
            }
        }
        campaign.setSanPhamChiTiets(variants);
    }

    private DotGiamGiaForm toForm(DotGiamGia campaign) {
        DotGiamGiaForm form = new DotGiamGiaForm();
        form.setMaDot(campaign.getMaDot());
        form.setTenDot(campaign.getTenDot());
        form.setKieuGiamGia(campaign.getKieuGiamGia());
        form.setGiaTriGiam(campaign.getGiaTriGiam());
        form.setNgayBatDau(formatDateTime(campaign.getNgayBatDau()));
        form.setNgayKetThuc(formatDateTime(campaign.getNgayKetThuc()));
        form.setTrangThai(campaign.getTrangThai());
        campaign.getSanPhams().forEach(product -> form.getIdSanPhams().add(product.getId()));
        campaign.getSanPhamChiTiets().forEach(variant -> form.getIdSanPhamChiTiets().add(variant.getId()));
        return form;
    }

    private String validate(DotGiamGiaForm form, Integer currentId) {
        String code = StringUtils.trimWhitespace(form.getMaDot());
        String name = StringUtils.trimWhitespace(form.getTenDot());
        if (!StringUtils.hasText(code)) return "Mã đợt giảm giá không được để trống.";
        if (!code.matches("^[A-Za-z0-9_-]+$") || code.length() > 50) {
            return "Mã đợt chỉ gồm chữ, số, dấu gạch ngang hoặc gạch dưới và tối đa 50 ký tự.";
        }
        if (dotGiamGiaRepository.findByMaDotIgnoreCase(code)
                .filter(item -> !item.getId().equals(currentId))
                .isPresent()) return "Mã đợt giảm giá đã tồn tại.";
        if (!StringUtils.hasText(name) || name.length() > 150) return "Tên đợt giảm giá từ 1 đến 150 ký tự.";
        if (!"PERCENT".equals(form.getKieuGiamGia()) && !"AMOUNT".equals(form.getKieuGiamGia())) {
            return "Hình thức giảm giá không hợp lệ.";
        }
        if (form.getGiaTriGiam() == null || form.getGiaTriGiam().compareTo(BigDecimal.ZERO) <= 0) {
            return "Giá trị giảm phải lớn hơn 0.";
        }
        if ("PERCENT".equals(form.getKieuGiamGia()) && form.getGiaTriGiam().compareTo(BigDecimal.valueOf(100)) > 0) {
            return "Giảm theo phần trăm không được vượt quá 100%.";
        }
        if (form.getIdSanPhams() == null || form.getIdSanPhams().isEmpty()) return "Vui lòng chọn ít nhất một sản phẩm.";
        if (form.getIdSanPhamChiTiets() == null || form.getIdSanPhamChiTiets().isEmpty()) {
            return "Vui lòng chọn ít nhất một biến thể sản phẩm.";
        }
        LocalDateTime from = parseDateTime(form.getNgayBatDau());
        LocalDateTime to = parseDateTime(form.getNgayKetThuc());
        if (from == null || to == null) return "Vui lòng nhập ngày bắt đầu và ngày kết thúc.";
        if (!to.isAfter(from)) return "Ngày kết thúc phải sau ngày bắt đầu.";
        return null;
    }

    private boolean matchesKeyword(DotGiamGia item, String keyword) {
        if (!StringUtils.hasText(keyword)) return true;
        String query = keyword.toLowerCase(Locale.ROOT);
        return (item.getMaDot() != null && item.getMaDot().toLowerCase(Locale.ROOT).contains(query))
                || (item.getTenDot() != null && item.getTenDot().toLowerCase(Locale.ROOT).contains(query));
    }

    private String statusKey(DotGiamGia item) {
        return switch (item.getTrangThaiHienThi()) {
            case "Sắp diễn ra" -> "SAP_DIEN_RA";
            case "Đang diễn ra" -> "DANG_DIEN_RA";
            case "Bị vô hiệu hóa" -> "VO_HIEU_HOA";
            default -> "DA_KET_THUC";
        };
    }

    private LocalDate parseDate(String value) {
        try { return StringUtils.hasText(value) ? LocalDate.parse(value) : null; }
        catch (DateTimeParseException exception) { return null; }
    }

    private LocalDateTime parseDateTime(String value) {
        try { return StringUtils.hasText(value) ? LocalDateTime.parse(value, DATE_TIME_FORMATTER) : null; }
        catch (DateTimeParseException exception) { return null; }
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? null : value.format(DATE_TIME_FORMATTER);
    }
}
