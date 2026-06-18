package com.example.datn_su26.controller;

import com.example.datn_su26.dto.ThuocTinhForm;
import com.example.datn_su26.dto.ThuocTinhItemView;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.repository.KichThuocRepository;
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
@RequestMapping("/admin/kich-thuoc")
public class KichThuocController {

    private static final String BASE_PATH = "/admin/kich-thuoc";

    private final KichThuocRepository kichThuocRepository;
    private final DatabaseIdentityService databaseIdentityService;

    public KichThuocController(
            KichThuocRepository kichThuocRepository,
            DatabaseIdentityService databaseIdentityService) {
        this.kichThuocRepository = kichThuocRepository;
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
                ? kichThuocRepository.findByTenKichThuocContainingIgnoreCaseOrderByIdDesc(trimmedKeyword)
                : kichThuocRepository.findAllByOrderByIdDesc())
                .stream()
                .map(kichThuoc -> new ThuocTinhItemView(
                        kichThuoc.getId(),
                        kichThuoc.getTenKichThuoc(),
                        kichThuoc.getTrangThai()))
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
        addFormAttributes(model, BASE_PATH + "/them", "Thêm size");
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

        KichThuoc kichThuoc = new KichThuoc();
        kichThuoc.setTenKichThuoc(form.getTen().trim());
        kichThuoc.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        kichThuocRepository.save(kichThuoc);
        redirectAttributes.addFlashAttribute("success", "Thêm size thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        KichThuoc kichThuoc = kichThuocRepository.findById(id).orElse(null);
        if (kichThuoc == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy size.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            ThuocTinhForm form = new ThuocTinhForm();
            form.setId(kichThuoc.getId());
            form.setTen(kichThuoc.getTenKichThuoc());
            form.setTrangThai(kichThuoc.getTrangThai());
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật size");
        return "admin/thuoc-tinh/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") ThuocTinhForm form,
            RedirectAttributes redirectAttributes) {
        KichThuoc kichThuoc = kichThuocRepository.findById(id).orElse(null);
        if (kichThuoc == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy size.");
            return "redirect:" + BASE_PATH;
        }

        String error = validate(form, id);
        if (error != null) {
            form.setId(id);
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/" + id + "/sua";
        }

        kichThuoc.setTenKichThuoc(form.getTen().trim());
        kichThuoc.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        kichThuocRepository.save(kichThuoc);
        redirectAttributes.addFlashAttribute("success", "Cập nhật size thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        KichThuoc kichThuoc = kichThuocRepository.findById(id).orElse(null);
        if (kichThuoc == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy size.");
            return "redirect:" + BASE_PATH;
        }

        try {
            kichThuocRepository.delete(kichThuoc);
            databaseIdentityService.keepNextIdentityAfterDeletedId("kich_thuoc", "id_kich_thuoc", id);
            redirectAttributes.addFlashAttribute("success", "Xóa size thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa size vì đang có sản phẩm chi tiết sử dụng.");
        }
        return "redirect:" + BASE_PATH;
    }

    private void addListAttributes(Model model, List<ThuocTinhItemView> items, String keyword) {
        model.addAttribute("items", items);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý size");
        model.addAttribute("entityName", "size");
        model.addAttribute("nameLabel", "Tên size");
        model.addAttribute("placeholder", "Ví dụ: 39, 40, 41");
        model.addAttribute("basePath", BASE_PATH);
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("entityName", "size");
        model.addAttribute("nameLabel", "Tên size");
        model.addAttribute("placeholder", "Ví dụ: 39, 40, 41");
        model.addAttribute("basePath", BASE_PATH);
        model.addAttribute("formAction", formAction);
    }

    private String validate(ThuocTinhForm form, Integer currentId) {
        String ten = StringUtils.trimWhitespace(form.getTen());
        if (!StringUtils.hasText(ten)) {
            return "Tên size không được để trống.";
        }
        if (ten.length() > 50) {
            return "Tên size không được vượt quá 50 ký tự.";
        }

        boolean duplicated = currentId == null
                ? kichThuocRepository.existsByTenKichThuocIgnoreCase(ten)
                : kichThuocRepository.existsByTenKichThuocIgnoreCaseAndIdNot(ten, currentId);
        if (duplicated) {
            return "Tên size đã tồn tại.";
        }
        return null;
    }
}
