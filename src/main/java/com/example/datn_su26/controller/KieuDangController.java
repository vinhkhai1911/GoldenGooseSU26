package com.example.datn_su26.controller;

import com.example.datn_su26.dto.ThuocTinhForm;
import com.example.datn_su26.dto.ThuocTinhItemView;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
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
@RequestMapping("/admin/kieu-dang")
public class KieuDangController {

    private static final String BASE_PATH = "/admin/kieu-dang";

    private final KieuDangRepository kieuDangRepository;
    private final DatabaseIdentityService databaseIdentityService;

    public KieuDangController(
            KieuDangRepository kieuDangRepository,
            DatabaseIdentityService databaseIdentityService) {
        this.kieuDangRepository = kieuDangRepository;
        this.databaseIdentityService = databaseIdentityService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<ThuocTinhItemView> items = (StringUtils.hasText(trimmedKeyword)
                ? kieuDangRepository.findByTenKieuDangContainingIgnoreCaseOrderByIdDesc(trimmedKeyword)
                : kieuDangRepository.findAllByOrderByIdDesc())
                .stream()
                .map(kieuDang -> new ThuocTinhItemView(
                        kieuDang.getId(),
                        kieuDang.getTenKieuDang(),
                        kieuDang.getTrangThai()))
                .toList();

        addListAttributes(model, items, trimmedKeyword);
        return "admin/thuoc-tinh/index";
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            ThuocTinhForm form = new ThuocTinhForm();
            form.setTrangThai(true);
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/them", "Thêm kiểu dáng");
        return "admin/thuoc-tinh/form";
    }

    @PostMapping("/them")
    public String create(@ModelAttribute("form") ThuocTinhForm form, RedirectAttributes redirectAttributes) {
        form.setId(null);
        String error = validate(form, null);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/them";
        }

        KieuDang kieuDang = new KieuDang();
        kieuDang.setTenKieuDang(form.getTen().trim());
        kieuDang.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        kieuDangRepository.save(kieuDang);
        redirectAttributes.addFlashAttribute("success", "Thêm kiểu dáng thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        KieuDang kieuDang = kieuDangRepository.findById(id).orElse(null);
        if (kieuDang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy kiểu dáng.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            ThuocTinhForm form = new ThuocTinhForm();
            form.setId(kieuDang.getId());
            form.setTen(kieuDang.getTenKieuDang());
            form.setTrangThai(kieuDang.getTrangThai());
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật kiểu dáng");
        return "admin/thuoc-tinh/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") ThuocTinhForm form,
            RedirectAttributes redirectAttributes) {
        KieuDang kieuDang = kieuDangRepository.findById(id).orElse(null);
        if (kieuDang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy kiểu dáng.");
            return "redirect:" + BASE_PATH;
        }

        String error = validate(form, id);
        if (error != null) {
            form.setId(id);
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/" + id + "/sua";
        }

        kieuDang.setTenKieuDang(form.getTen().trim());
        kieuDang.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        kieuDangRepository.save(kieuDang);
        redirectAttributes.addFlashAttribute("success", "Cập nhật kiểu dáng thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        KieuDang kieuDang = kieuDangRepository.findById(id).orElse(null);
        if (kieuDang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy kiểu dáng.");
            return "redirect:" + BASE_PATH;
        }

        try {
            kieuDangRepository.delete(kieuDang);
            databaseIdentityService.keepNextIdentityAfterDeletedId("kieu_dang", "id_kieu_dang", id);
            redirectAttributes.addFlashAttribute("success", "Xóa kiểu dáng thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa kiểu dáng vì đang có sản phẩm chi tiết sử dụng.");
        }
        return "redirect:" + BASE_PATH;
    }

    private void addListAttributes(Model model, List<ThuocTinhItemView> items, String keyword) {
        model.addAttribute("items", items);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý kiểu dáng");
        model.addAttribute("entityName", "kiểu dáng");
        model.addAttribute("nameLabel", "Tên kiểu dáng");
        model.addAttribute("placeholder", "Ví dụ: Cổ thấp, Cổ cao");
        model.addAttribute("basePath", BASE_PATH);
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("entityName", "kiểu dáng");
        model.addAttribute("nameLabel", "Tên kiểu dáng");
        model.addAttribute("placeholder", "Ví dụ: Cổ thấp, Cổ cao");
        model.addAttribute("basePath", BASE_PATH);
        model.addAttribute("formAction", formAction);
    }

    private String validate(ThuocTinhForm form, Integer currentId) {
        String ten = StringUtils.trimWhitespace(form.getTen());
        if (!StringUtils.hasText(ten)) {
            return "Tên kiểu dáng không được để trống.";
        }
        if (ten.length() > 100) {
            return "Tên kiểu dáng không được vượt quá 100 ký tự.";
        }

        boolean duplicated = currentId == null
                ? kieuDangRepository.existsByTenKieuDangIgnoreCase(ten)
                : kieuDangRepository.existsByTenKieuDangIgnoreCaseAndIdNot(ten, currentId);
        if (duplicated) {
            return "Tên kiểu dáng đã tồn tại.";
        }
        return null;
    }
}
