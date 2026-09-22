package com.example.datn_su26.controller;

import com.example.datn_su26.dto.ThuocTinhForm;
import com.example.datn_su26.dto.ThuocTinhItemView;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.repository.MauSacRepository;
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
@RequestMapping("/admin/mau-sac")
public class MauSacController {

    private static final String BASE_PATH = "/admin/mau-sac";

    private final MauSacRepository mauSacRepository;
    private final DatabaseIdentityService databaseIdentityService;

    public MauSacController(MauSacRepository mauSacRepository, DatabaseIdentityService databaseIdentityService) {
        this.mauSacRepository = mauSacRepository;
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
                ? mauSacRepository.findByTenMauContainingIgnoreCaseOrderByIdDesc(trimmedKeyword)
                : mauSacRepository.findAllByOrderByIdDesc())
                .stream()
                .map(mauSac -> new ThuocTinhItemView(mauSac.getId(), mauSac.getTenMau(), mauSac.getTrangThai()))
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
        addFormAttributes(model, BASE_PATH + "/them", "Thêm màu sắc");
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

        MauSac mauSac = new MauSac();
        mauSac.setTenMau(form.getTen().trim());
        mauSac.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        mauSacRepository.save(mauSac);
        redirectAttributes.addFlashAttribute("success", "Thêm màu sắc thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        MauSac mauSac = mauSacRepository.findById(id).orElse(null);
        if (mauSac == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy màu sắc.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            ThuocTinhForm form = new ThuocTinhForm();
            form.setId(mauSac.getId());
            form.setTen(mauSac.getTenMau());
            form.setTrangThai(mauSac.getTrangThai());
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật màu sắc");
        return "admin/thuoc-tinh/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") ThuocTinhForm form,
            RedirectAttributes redirectAttributes) {
        MauSac mauSac = mauSacRepository.findById(id).orElse(null);
        if (mauSac == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy màu sắc.");
            return "redirect:" + BASE_PATH;
        }

        String error = validate(form, id);
        if (error != null) {
            form.setId(id);
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/" + id + "/sua";
        }

        mauSac.setTenMau(form.getTen().trim());
        mauSac.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        mauSacRepository.save(mauSac);
        redirectAttributes.addFlashAttribute("success", "Cập nhật màu sắc thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        MauSac mauSac = mauSacRepository.findById(id).orElse(null);
        if (mauSac == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy màu sắc.");
            return "redirect:" + BASE_PATH;
        }

        try {
            mauSacRepository.delete(mauSac);
            databaseIdentityService.keepNextIdentityAfterDeletedId("mau_sac", "id_mau_sac", id);
            redirectAttributes.addFlashAttribute("success", "Xóa màu sắc thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa màu sắc vì đang có sản phẩm chi tiết sử dụng.");
        }
        return "redirect:" + BASE_PATH;
    }

    private void addListAttributes(Model model, List<ThuocTinhItemView> items, String keyword) {
        model.addAttribute("items", items);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý màu sắc");
        model.addAttribute("entityName", "màu sắc");
        model.addAttribute("nameLabel", "Tên màu");
        model.addAttribute("placeholder", "Ví dụ: Trắng, Đen, Đỏ Đen");
        model.addAttribute("basePath", BASE_PATH);
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("entityName", "màu sắc");
        model.addAttribute("nameLabel", "Tên màu");
        model.addAttribute("placeholder", "Ví dụ: Trắng, Đen, Đỏ Đen");
        model.addAttribute("basePath", BASE_PATH);
        model.addAttribute("formAction", formAction);
    }

    private String validate(ThuocTinhForm form, Integer currentId) {
        String ten = StringUtils.trimWhitespace(form.getTen());
        if (!StringUtils.hasText(ten)) {
            return "Tên màu không được để trống.";
        }
        if (ten.length() > 50) {
            return "Tên màu không được vượt quá 50 ký tự.";
        }

        boolean duplicated = currentId == null
                ? mauSacRepository.existsByTenMauIgnoreCase(ten)
                : mauSacRepository.existsByTenMauIgnoreCaseAndIdNot(ten, currentId);
        if (duplicated) {
            return "Tên màu đã tồn tại.";
        }
        return null;
    }
}
