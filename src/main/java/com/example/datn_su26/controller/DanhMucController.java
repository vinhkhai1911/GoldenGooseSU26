package com.example.datn_su26.controller;

import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.service.DanhMucHistoryService;
import com.example.datn_su26.service.DanhMucIdentityService;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/admin/danh-muc")
public class DanhMucController {

    private final DanhMucRepository danhMucRepository;
    private final DanhMucIdentityService danhMucIdentityService;
    private final DanhMucHistoryService danhMucHistoryService;

    public DanhMucController(
            DanhMucRepository danhMucRepository,
            DanhMucIdentityService danhMucIdentityService,
            DanhMucHistoryService danhMucHistoryService) {
        this.danhMucRepository = danhMucRepository;
        this.danhMucIdentityService = danhMucIdentityService;
        this.danhMucHistoryService = danhMucHistoryService;
    }

    @InitBinder("danhMuc")
    public void initDanhMucBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<DanhMuc> danhMucs = StringUtils.hasText(trimmedKeyword)
                ? danhMucRepository.findByTenDanhMucContainingIgnoreCaseOrderByIdDesc(trimmedKeyword)
                : danhMucRepository.findAllByOrderByIdDesc();

        model.addAttribute("danhMucs", danhMucs);
        model.addAttribute("keyword", trimmedKeyword);
        return "admin/danh-muc/index";
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("danhMuc")) {
            DanhMuc danhMuc = new DanhMuc();
            danhMuc.setTrangThai(true);
            model.addAttribute("danhMuc", danhMuc);
        }
        model.addAttribute("formAction", "/admin/danh-muc/them");
        model.addAttribute("pageTitle", "Thêm danh mục");
        return "admin/danh-muc/form";
    }

    @GetMapping("/lich-su")
    public String deletedHistory(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        model.addAttribute("histories", danhMucHistoryService.findAll(trimmedKeyword));
        model.addAttribute("keyword", trimmedKeyword);
        return "admin/danh-muc/lich-su";
    }

    @PostMapping("/them")
    public String create(@ModelAttribute DanhMuc danhMuc, RedirectAttributes redirectAttributes) {
        danhMuc.setId(null);
        String error = validateDanhMuc(danhMuc, null);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("danhMuc", danhMuc);
            return "redirect:/admin/danh-muc/them";
        }

        DanhMuc newDanhMuc = new DanhMuc();
        newDanhMuc.setTenDanhMuc(danhMuc.getTenDanhMuc().trim());
        newDanhMuc.setTrangThai(Boolean.TRUE.equals(danhMuc.getTrangThai()));
        danhMucRepository.save(newDanhMuc);
        redirectAttributes.addFlashAttribute("success", "Thêm danh mục thành công.");
        return "redirect:/admin/danh-muc";
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        DanhMuc danhMuc = danhMucRepository.findById(id).orElse(null);
        if (danhMuc == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục.");
            return "redirect:/admin/danh-muc";
        }

        if (!model.containsAttribute("danhMuc")) {
            model.addAttribute("danhMuc", danhMuc);
        }
        model.addAttribute("formAction", "/admin/danh-muc/" + id + "/sua");
        model.addAttribute("pageTitle", "Cập nhật danh mục");
        return "admin/danh-muc/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute DanhMuc form,
            RedirectAttributes redirectAttributes) {
        DanhMuc danhMuc = danhMucRepository.findById(id).orElse(null);
        if (danhMuc == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục.");
            return "redirect:/admin/danh-muc";
        }

        String error = validateDanhMuc(form, id);
        if (error != null) {
            form.setId(id);
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("danhMuc", form);
            return "redirect:/admin/danh-muc/" + id + "/sua";
        }

        danhMuc.setTenDanhMuc(form.getTenDanhMuc().trim());
        danhMuc.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        danhMucRepository.save(danhMuc);
        redirectAttributes.addFlashAttribute("success", "Cập nhật danh mục thành công.");
        return "redirect:/admin/danh-muc";
    }

    @PostMapping("/{id}/xoa")
    public String delete(
            @PathVariable Integer id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        DanhMuc danhMuc = danhMucRepository.findById(id).orElse(null);
        if (danhMuc == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục.");
            return "redirect:/admin/danh-muc";
        }

        try {
            danhMucRepository.delete(danhMuc);
            danhMucHistoryService.recordDeletedCategory(danhMuc, currentUsername(authentication));
            danhMucIdentityService.keepNextIdentityAfterDeletedId(id);
            redirectAttributes.addFlashAttribute("success", "Xóa danh mục thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa danh mục vì đang có sản phẩm sử dụng danh mục này.");
        }
        return "redirect:/admin/danh-muc";
    }

    private String currentUsername(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "system";
        }
        return authentication.getName();
    }

    private String validateDanhMuc(DanhMuc danhMuc, Integer currentId) {
        String tenDanhMuc = StringUtils.trimWhitespace(danhMuc.getTenDanhMuc());
        if (!StringUtils.hasText(tenDanhMuc)) {
            return "Tên danh mục không được để trống.";
        }
        if (tenDanhMuc.length() > 150) {
            return "Tên danh mục không được vượt quá 150 ký tự.";
        }

        boolean duplicated = currentId == null
                ? danhMucRepository.existsByTenDanhMucIgnoreCase(tenDanhMuc)
                : danhMucRepository.existsByTenDanhMucIgnoreCaseAndIdNot(tenDanhMuc, currentId);
        if (duplicated) {
            return "Tên danh mục đã tồn tại.";
        }
        return null;
    }
}
