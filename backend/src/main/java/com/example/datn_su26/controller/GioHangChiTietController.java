package com.example.datn_su26.controller;

import com.example.datn_su26.dto.GioHangChiTietForm;
import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.GioHangRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import com.example.datn_su26.service.GioHangStockService;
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
@RequestMapping("/admin/gio-hang/{idGioHang}/chi-tiet")
public class GioHangChiTietController {

    private final GioHangRepository gioHangRepository;
    private final GioHangChiTietRepository gioHangChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final DatabaseIdentityService databaseIdentityService;
    private final GioHangStockService gioHangStockService;

    public GioHangChiTietController(
            GioHangRepository gioHangRepository,
            GioHangChiTietRepository gioHangChiTietRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            DatabaseIdentityService databaseIdentityService,
            GioHangStockService gioHangStockService) {
        this.gioHangRepository = gioHangRepository;
        this.gioHangChiTietRepository = gioHangChiTietRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.databaseIdentityService = databaseIdentityService;
        this.gioHangStockService = gioHangStockService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @PathVariable Integer idGioHang,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model,
            RedirectAttributes redirectAttributes) {
        GioHang gioHang = findGioHang(idGioHang);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:/admin/gio-hang";
        }

        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<GioHangChiTiet> items = StringUtils.hasText(trimmedKeyword)
                ? gioHangChiTietRepository.searchByGioHangAndKeyword(gioHang, trimmedKeyword)
                : gioHangChiTietRepository.findByGioHangOrderByIdDesc(gioHang);

        model.addAttribute("gioHang", gioHang);
        model.addAttribute("items", items);
        model.addAttribute("keyword", trimmedKeyword);
        return "admin/gio-hang/chi-tiet/index";
    }

    @GetMapping("/them")
    public String createForm(
            @PathVariable Integer idGioHang,
            Model model,
            RedirectAttributes redirectAttributes) {
        GioHang gioHang = findGioHang(idGioHang);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:/admin/gio-hang";
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new GioHangChiTietForm());
        }
        addFormAttributes(model, gioHang, "/admin/gio-hang/" + idGioHang + "/chi-tiet/them", "Thêm chi tiết giỏ hàng");
        return "admin/gio-hang/chi-tiet/form";
    }

    @PostMapping("/them")
    @Transactional
    public String create(
            @PathVariable Integer idGioHang,
            @ModelAttribute("form") GioHangChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        GioHang gioHang = findGioHang(idGioHang);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:/admin/gio-hang";
        }
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/gio-hang/" + idGioHang + "/chi-tiet/them",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng sản phẩm chi tiết và số lượng.");
        }

        SanPhamChiTiet sanPhamChiTiet = findSanPhamChiTiet(form.getIdSanPhamChiTiet());
        String error = validate(form, gioHang, sanPhamChiTiet, null);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, "/admin/gio-hang/" + idGioHang + "/chi-tiet/them", error);
        }

        GioHangChiTiet item = new GioHangChiTiet();
        applyForm(item, gioHang, sanPhamChiTiet, form);
        gioHangStockService.reserveStock(sanPhamChiTiet, form.getSoLuong());
        gioHangChiTietRepository.save(item);
        redirectAttributes.addFlashAttribute("success", "Thêm chi tiết giỏ hàng thành công.");
        return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
    }

    @GetMapping("/{idChiTiet}/sua")
    public String updateForm(
            @PathVariable Integer idGioHang,
            @PathVariable Integer idChiTiet,
            Model model,
            RedirectAttributes redirectAttributes) {
        GioHang gioHang = findGioHang(idGioHang);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:/admin/gio-hang";
        }
        if (!gioHang.isDangSuDung()) {
            redirectAttributes.addFlashAttribute("error", "Chỉ được chỉnh sửa chi tiết của giỏ hàng đang sử dụng.");
            return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
        }

        GioHangChiTiet item = findItem(gioHang, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết giỏ hàng.");
            return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(item));
        }
        addFormAttributes(
                model,
                gioHang,
                "/admin/gio-hang/" + idGioHang + "/chi-tiet/" + idChiTiet + "/sua",
                "Cập nhật chi tiết giỏ hàng");
        return "admin/gio-hang/chi-tiet/form";
    }

    @PostMapping("/{idChiTiet}/sua")
    @Transactional
    public String update(
            @PathVariable Integer idGioHang,
            @PathVariable Integer idChiTiet,
            @ModelAttribute("form") GioHangChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        GioHang gioHang = findGioHang(idGioHang);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:/admin/gio-hang";
        }

        GioHangChiTiet item = findItem(gioHang, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết giỏ hàng.");
            return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
        }

        form.setId(idChiTiet);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/gio-hang/" + idGioHang + "/chi-tiet/" + idChiTiet + "/sua",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng sản phẩm chi tiết và số lượng.");
        }

        SanPhamChiTiet sanPhamChiTiet = findSanPhamChiTiet(form.getIdSanPhamChiTiet());
        String error = validate(form, gioHang, sanPhamChiTiet, item);
        if (error != null) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/gio-hang/" + idGioHang + "/chi-tiet/" + idChiTiet + "/sua",
                    error);
        }

        gioHangStockService.releaseStock(item.getSanPhamChiTiet(), item.getSoLuong());
        applyForm(item, gioHang, sanPhamChiTiet, form);
        gioHangStockService.reserveStock(sanPhamChiTiet, form.getSoLuong());
        gioHangChiTietRepository.save(item);
        redirectAttributes.addFlashAttribute("success", "Cập nhật chi tiết giỏ hàng thành công.");
        return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
    }

    @PostMapping("/{idChiTiet}/xoa")
    @Transactional
    public String delete(
            @PathVariable Integer idGioHang,
            @PathVariable Integer idChiTiet,
            RedirectAttributes redirectAttributes) {
        GioHang gioHang = findGioHang(idGioHang);
        if (gioHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy giỏ hàng.");
            return "redirect:/admin/gio-hang";
        }
        if (!gioHang.isDangSuDung()) {
            redirectAttributes.addFlashAttribute("error", "Chỉ được chỉnh sửa chi tiết của giỏ hàng đang sử dụng.");
            return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
        }

        GioHangChiTiet item = findItem(gioHang, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết giỏ hàng.");
            return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
        }

        gioHangStockService.releaseStock(item.getSanPhamChiTiet(), item.getSoLuong());
        gioHangChiTietRepository.delete(item);
        databaseIdentityService.keepNextIdentityAfterDeletedId("gio_hang_chi_tiet", "id_ghct", idChiTiet);
        redirectAttributes.addFlashAttribute("success", "Xóa chi tiết giỏ hàng thành công và đã hoàn lại số lượng sản phẩm.");
        return "redirect:/admin/gio-hang/" + idGioHang + "/chi-tiet";
    }

    private void applyForm(
            GioHangChiTiet item,
            GioHang gioHang,
            SanPhamChiTiet sanPhamChiTiet,
            GioHangChiTietForm form) {
        item.setGioHang(gioHang);
        item.setSanPhamChiTiet(sanPhamChiTiet);
        item.setSoLuong(form.getSoLuong());
    }

    private GioHangChiTietForm toForm(GioHangChiTiet item) {
        GioHangChiTietForm form = new GioHangChiTietForm();
        form.setId(item.getId());
        form.setIdSanPhamChiTiet(item.getSanPhamChiTiet() == null ? null : item.getSanPhamChiTiet().getId());
        form.setSoLuong(item.getSoLuong());
        return form;
    }

    private void addFormAttributes(Model model, GioHang gioHang, String formAction, String pageTitle) {
        model.addAttribute("gioHang", gioHang);
        model.addAttribute("sanPhamChiTiets", sanPhamChiTietRepository.findAllByOrderByIdDesc());
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
    }

    private String redirectWithFormError(
            GioHangChiTietForm form,
            RedirectAttributes redirectAttributes,
            String redirectPath,
            String message) {
        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("form", form);
        return "redirect:" + redirectPath;
    }

    private String validate(
            GioHangChiTietForm form,
            GioHang gioHang,
            SanPhamChiTiet sanPhamChiTiet,
            GioHangChiTiet currentItem) {
        if (!gioHang.isDangSuDung()) {
            return "Chỉ được chỉnh sửa chi tiết của giỏ hàng đang sử dụng.";
        }
        if (sanPhamChiTiet == null) {
            return "Vui lòng chọn sản phẩm chi tiết.";
        }
        if (!sanPhamChiTiet.isDangHoatDong()) {
            return "Sản phẩm chi tiết đã ngừng hoạt động.";
        }
        if (sanPhamChiTiet.getSanPham() == null || !sanPhamChiTiet.getSanPham().isDangHoatDong()) {
            return "Sản phẩm đã ngừng hoạt động.";
        }
        if (form.getSoLuong() == null) {
            return "Số lượng không được để trống.";
        }
        if (form.getSoLuong() <= 0) {
            return "Số lượng phải lớn hơn 0.";
        }

        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        int currentQuantity = getCurrentReservedQuantity(currentItem, sanPhamChiTiet);
        if (form.getSoLuong() > stock + currentQuantity) {
            return "Số lượng trong giỏ không được vượt quá tồn kho.";
        }

        Integer currentId = currentItem == null ? null : currentItem.getId();
        boolean duplicated = currentId == null
                ? gioHangChiTietRepository.existsByGioHangAndSanPhamChiTiet(gioHang, sanPhamChiTiet)
                : gioHangChiTietRepository.existsByGioHangAndSanPhamChiTietAndIdNot(
                        gioHang, sanPhamChiTiet, currentId);
        if (duplicated) {
            return "Sản phẩm chi tiết này đã có trong giỏ hàng.";
        }
        return null;
    }

    private int getCurrentReservedQuantity(GioHangChiTiet currentItem, SanPhamChiTiet sanPhamChiTiet) {
        if (currentItem == null
                || currentItem.getSanPhamChiTiet() == null
                || currentItem.getSanPhamChiTiet().getId() == null
                || sanPhamChiTiet == null
                || !currentItem.getSanPhamChiTiet().getId().equals(sanPhamChiTiet.getId())) {
            return 0;
        }
        return currentItem.getSoLuong() == null ? 0 : currentItem.getSoLuong();
    }

    private GioHang findGioHang(Integer idGioHang) {
        return idGioHang == null ? null : gioHangRepository.findById(idGioHang).orElse(null);
    }

    private GioHangChiTiet findItem(GioHang gioHang, Integer idChiTiet) {
        return idChiTiet == null ? null : gioHangChiTietRepository.findByIdAndGioHang(idChiTiet, gioHang).orElse(null);
    }

    private SanPhamChiTiet findSanPhamChiTiet(Integer idSanPhamChiTiet) {
        return idSanPhamChiTiet == null ? null : sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
    }
}
