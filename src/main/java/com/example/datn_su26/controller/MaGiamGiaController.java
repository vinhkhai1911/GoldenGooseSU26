package com.example.datn_su26.controller;

import com.example.datn_su26.dto.MaGiamGiaForm;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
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
@RequestMapping("/admin/ma-giam-gia")
public class MaGiamGiaController {

    private static final String BASE_PATH = "/admin/ma-giam-gia";
    private static final DateTimeFormatter DT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final MaGiamGiaRepository maGiamGiaRepository;

    public MaGiamGiaController(MaGiamGiaRepository maGiamGiaRepository) {
        this.maGiamGiaRepository = maGiamGiaRepository;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    // ── LIST ──

    @GetMapping
    public String index(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<MaGiamGia> list = StringUtils.hasText(trimmedKeyword)
                ? maGiamGiaRepository.searchByMaCode(trimmedKeyword)
                : maGiamGiaRepository.findAllByOrderByIdDesc();

        model.addAttribute("maGiamGias", list);
        model.addAttribute("keyword", trimmedKeyword);
        return "admin/ma-giam-gia/index";
    }

    // ── CREATE ──

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            MaGiamGiaForm form = new MaGiamGiaForm();
            form.setTrangThai(true);
            model.addAttribute("form", form);
        }
        model.addAttribute("formAction", BASE_PATH + "/them");
        model.addAttribute("pageTitle", "Thêm mã giảm giá");
        return "admin/ma-giam-gia/form";
    }

    @PostMapping("/them")
    public String create(@ModelAttribute("form") MaGiamGiaForm form, RedirectAttributes redirectAttributes) {
        form.setId(null);
        String error = validate(form, null);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/them";
        }

        MaGiamGia entity = new MaGiamGia();
        applyFormToEntity(form, entity);
        entity.setSoLuongDaDung(0);
        maGiamGiaRepository.save(entity);
        redirectAttributes.addFlashAttribute("success", "Thêm mã giảm giá thành công.");
        return "redirect:" + BASE_PATH;
    }

    // ── UPDATE ──

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        MaGiamGia entity = maGiamGiaRepository.findById(id).orElse(null);
        if (entity == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã giảm giá.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            MaGiamGiaForm form = entityToForm(entity);
            model.addAttribute("form", form);
        }
        model.addAttribute("formAction", BASE_PATH + "/" + id + "/sua");
        model.addAttribute("pageTitle", "Cập nhật mã giảm giá");
        return "admin/ma-giam-gia/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") MaGiamGiaForm form,
            RedirectAttributes redirectAttributes) {
        MaGiamGia entity = maGiamGiaRepository.findById(id).orElse(null);
        if (entity == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã giảm giá.");
            return "redirect:" + BASE_PATH;
        }

        String error = validate(form, id);
        if (error != null) {
            form.setId(id);
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/" + id + "/sua";
        }

        applyFormToEntity(form, entity);
        maGiamGiaRepository.save(entity);
        redirectAttributes.addFlashAttribute("success", "Cập nhật mã giảm giá thành công.");
        return "redirect:" + BASE_PATH;
    }

    // ── DELETE ──

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        MaGiamGia entity = maGiamGiaRepository.findById(id).orElse(null);
        if (entity == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã giảm giá.");
            return "redirect:" + BASE_PATH;
        }

        try {
            maGiamGiaRepository.delete(entity);
            redirectAttributes.addFlashAttribute("success", "Xóa mã giảm giá thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa mã giảm giá vì đã có đơn hàng sử dụng mã này.");
        }
        return "redirect:" + BASE_PATH;
    }

    // ── Helpers ──

    private void applyFormToEntity(MaGiamGiaForm form, MaGiamGia entity) {
        entity.setMaCode(form.getMaCode().trim().toUpperCase());
        entity.setKieuGiamGia(form.getKieuGiamGia());
        entity.setGiaTriGiam(form.getGiaTriGiam());
        entity.setGiaTriGiamToiDa(form.getGiaTriGiamToiDa());
        entity.setGiaTriToiThieu(form.getGiaTriToiThieu());
        entity.setSoLuong(form.getSoLuong());
        entity.setNgayBatDau(
                parseDateTime(form.getNgayBatDau())
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                            );

        entity.setNgayKetThuc(
                parseDateTime(form.getNgayKetThuc())
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                             );
        entity.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
    }

    private MaGiamGiaForm entityToForm(MaGiamGia entity) {
        MaGiamGiaForm form = new MaGiamGiaForm();

        form.setId(entity.getId());
        form.setMaCode(entity.getMaCode());
        form.setKieuGiamGia(entity.getKieuGiamGia());
        form.setGiaTriGiam(entity.getGiaTriGiam());
        form.setGiaTriGiamToiDa(entity.getGiaTriGiamToiDa());
        form.setGiaTriToiThieu(entity.getGiaTriToiThieu());
        form.setSoLuong(entity.getSoLuong());
        form.setTrangThai(entity.getTrangThai());

        if (entity.getNgayBatDau() != null) {
            form.setNgayBatDau(
                    LocalDateTime.ofInstant(
                            entity.getNgayBatDau(),
                            ZoneId.systemDefault()
                                           ).format(DT_FORMATTER)
                              );
        }

        if (entity.getNgayKetThuc() != null) {
            form.setNgayKetThuc(
                    LocalDateTime.ofInstant(
                            entity.getNgayKetThuc(),
                            ZoneId.systemDefault()
                                           ).format(DT_FORMATTER)
                               );
        }

        return form;
    }

    private LocalDateTime parseDateTime(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim(), DT_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // ── Validation ──

    private String validate(MaGiamGiaForm form, Integer currentId) {
        String maCode = StringUtils.trimWhitespace(form.getMaCode());
        if (!StringUtils.hasText(maCode)) {
            return "Mã code không được để trống.";
        }
        if (maCode.length() > 50) {
            return "Mã code không được vượt quá 50 ký tự.";
        }
        if (!maCode.matches("^[A-Za-z0-9_]+$")) {
            return "Mã code chỉ được chứa chữ cái, số và dấu gạch dưới.";
        }

        boolean duplicated = currentId == null
                ? maGiamGiaRepository.existsByMaCodeIgnoreCase(maCode)
                : maGiamGiaRepository.existsByMaCodeIgnoreCaseAndIdNot(maCode, currentId);
        if (duplicated) {
            return "Mã code đã tồn tại.";
        }

        String kieuGiam = form.getKieuGiamGia();
        if (!StringUtils.hasText(kieuGiam) || (!"PERCENT".equals(kieuGiam) && !"AMOUNT".equals(kieuGiam))) {
            return "Kiểu giảm giá phải là PERCENT hoặc AMOUNT.";
        }

        if (form.getGiaTriGiam() == null || form.getGiaTriGiam().compareTo(BigDecimal.ZERO) <= 0) {
            return "Giá trị giảm phải lớn hơn 0.";
        }
        if ("PERCENT".equals(kieuGiam) && form.getGiaTriGiam().compareTo(new BigDecimal("100")) > 0) {
            return "Giá trị giảm theo phần trăm không được vượt quá 100%.";
        }

        if (form.getGiaTriGiamToiDa() != null && form.getGiaTriGiamToiDa().compareTo(BigDecimal.ZERO) < 0) {
            return "Giá trị giảm tối đa không được âm.";
        }
        if (form.getGiaTriToiThieu() != null && form.getGiaTriToiThieu().compareTo(BigDecimal.ZERO) < 0) {
            return "Giá trị đơn tối thiểu không được âm.";
        }

        if (form.getSoLuong() == null || form.getSoLuong() <= 0) {
            return "Số lượng phải lớn hơn 0.";
        }

        LocalDateTime batDau = parseDateTime(form.getNgayBatDau());
        LocalDateTime ketThuc = parseDateTime(form.getNgayKetThuc());
        if (batDau == null) {
            return "Ngày bắt đầu không được để trống.";
        }
        if (ketThuc == null) {
            return "Ngày kết thúc không được để trống.";
        }
        if (!ketThuc.isAfter(batDau)) {
            return "Ngày kết thúc phải sau ngày bắt đầu.";
        }

        return null;
    }
}
