package com.example.datn_su26.controller;

import com.example.datn_su26.dto.SanPhamForm;
import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import java.math.BigDecimal;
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
@RequestMapping("/admin/san-pham")
public class SanPhamController {

    private static final String BASE_PATH = "/admin/san-pham";
    private static final int PAGE_SIZE = 10;

    private final SanPhamRepository sanPhamRepository;
    private final DanhMucRepository danhMucRepository;
    private final DatabaseIdentityService databaseIdentityService;

    public SanPhamController(
            SanPhamRepository sanPhamRepository,
            DanhMucRepository danhMucRepository,
            DatabaseIdentityService databaseIdentityService) {
        this.sanPhamRepository = sanPhamRepository;
        this.danhMucRepository = danhMucRepository;
        this.databaseIdentityService = databaseIdentityService;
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
        List<SanPham> sanPhams = StringUtils.hasText(trimmedKeyword)
                ? sanPhamRepository.searchByKeyword(trimmedKeyword)
                : sanPhamRepository.findAllByOrderByIdDesc();

        int totalItems = sanPhams.size();
        int totalPages = Math.max(1, (totalItems + PAGE_SIZE - 1) / PAGE_SIZE);
        int currentPage = Math.min(Math.max(page, 1), totalPages);
        int fromIndex = Math.min((currentPage - 1) * PAGE_SIZE, totalItems);
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        model.addAttribute("sanPhams", sanPhams.subList(fromIndex, toIndex));
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "admin/san-pham/index";
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            SanPhamForm form = new SanPhamForm();
            form.setTrangThai(true);
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/them", "Thêm sản phẩm");
        return "admin/san-pham/form";
    }

    @PostMapping("/them")
    public String create(@ModelAttribute("form") SanPhamForm form, RedirectAttributes redirectAttributes) {
        form.setId(null);
        DanhMuc danhMuc = findDanhMuc(form.getIdDanhMuc());
        String error = validate(form, danhMuc, null);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/them";
        }

        SanPham sanPham = new SanPham();
        sanPham.setDanhMuc(danhMuc);
        sanPham.setTenSanPham(form.getTenSanPham().trim());
        sanPham.setGiaGoc(form.getGiaGoc());
        sanPham.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        sanPhamRepository.save(sanPham);
        redirectAttributes.addFlashAttribute("success", "Thêm sản phẩm thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        SanPham sanPham = sanPhamRepository.findById(id).orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(sanPham));
        }
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật sản phẩm");
        return "admin/san-pham/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") SanPhamForm form,
            RedirectAttributes redirectAttributes) {
        SanPham sanPham = sanPhamRepository.findById(id).orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:" + BASE_PATH;
        }

        DanhMuc danhMuc = findDanhMuc(form.getIdDanhMuc());
        String error = validate(form, danhMuc, id);
        if (error != null) {
            form.setId(id);
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/" + id + "/sua";
        }

        sanPham.setDanhMuc(danhMuc);
        sanPham.setTenSanPham(form.getTenSanPham().trim());
        sanPham.setGiaGoc(form.getGiaGoc());
        sanPham.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        sanPhamRepository.save(sanPham);
        redirectAttributes.addFlashAttribute("success", "Cập nhật sản phẩm thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        SanPham sanPham = sanPhamRepository.findById(id).orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:" + BASE_PATH;
        }

        try {
            sanPhamRepository.delete(sanPham);
            databaseIdentityService.keepNextIdentityAfterDeletedId("san_pham", "id_san_pham", id);
            redirectAttributes.addFlashAttribute("success", "Xóa sản phẩm thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa sản phẩm vì đang có dữ liệu chi tiết, ảnh, đánh giá hoặc yêu thích liên quan.");
        }
        return "redirect:" + BASE_PATH;
    }

    private SanPhamForm toForm(SanPham sanPham) {
        SanPhamForm form = new SanPhamForm();
        form.setId(sanPham.getId());
        form.setIdDanhMuc(sanPham.getDanhMuc() == null ? null : sanPham.getDanhMuc().getId());
        form.setTenSanPham(sanPham.getTenSanPham());
        form.setGiaGoc(sanPham.getGiaGoc());
        form.setTrangThai(sanPham.getTrangThai());
        return form;
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        model.addAttribute("categories", danhMucRepository.findAllByOrderByIdDesc());
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
    }

    private DanhMuc findDanhMuc(Integer idDanhMuc) {
        return idDanhMuc == null ? null : danhMucRepository.findById(idDanhMuc).orElse(null);
    }

    private String validate(
            SanPhamForm form,
            DanhMuc danhMuc,
            Integer currentId) {
        if (danhMuc == null || !Boolean.TRUE.equals(danhMuc.getTrangThai())) {
            return "Hang da ngung hoat dong, khong the chon.";
        }
        String tenSanPham = StringUtils.trimWhitespace(form.getTenSanPham());
        if (!StringUtils.hasText(tenSanPham)) {
            return "Tên sản phẩm không được để trống.";
        }
        if (tenSanPham.length() > 200) {
            return "Tên sản phẩm không được vượt quá 200 ký tự.";
        }
        boolean duplicated = currentId == null
                ? sanPhamRepository.existsByTenSanPhamIgnoreCase(tenSanPham)
                : sanPhamRepository.existsByTenSanPhamIgnoreCaseAndIdNot(tenSanPham, currentId);
        if (duplicated) {
            return "Tên sản phẩm đã tồn tại.";
        }
        if (danhMuc == null) {
            return "Vui lòng chọn hãng.";
        }
        if (form.getGiaGoc() == null) {
            return "Giá gốc không được để trống.";
        }
        if (form.getGiaGoc().compareTo(BigDecimal.ZERO) < 0) {
            return "Giá gốc không được nhỏ hơn 0.";
        }
        return null;
    }

}
