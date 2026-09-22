package com.example.datn_su26.controller;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.SanPhamChiTietForm;
import com.example.datn_su26.entity.ChatLieu;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.KichThuocRepository;
import com.example.datn_su26.repository.ChatLieuRepository;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.repository.MauSacRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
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
@RequestMapping("/admin/san-pham-chi-tiet")
public class SanPhamChiTietController {

    private static final String BASE_PATH = "/admin/san-pham-chi-tiet";
    private static final int PAGE_SIZE = 10;
    private static final int MAX_QUANTITY = 1_000_000;
    private static final BigDecimal MAX_PRICE = new BigDecimal("9999999999999999.99");
    private static final BigDecimal HIGH_TOP_STYLE_SURCHARGE = new BigDecimal("500000");

    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final SanPhamRepository sanPhamRepository;
    private final KichThuocRepository kichThuocRepository;
    private final KieuDangRepository kieuDangRepository;
    private final MauSacRepository mauSacRepository;
    private final ChatLieuRepository chatLieuRepository;
    private final DatabaseIdentityService databaseIdentityService;

    public SanPhamChiTietController(
            SanPhamChiTietRepository sanPhamChiTietRepository,
            SanPhamRepository sanPhamRepository,
            KichThuocRepository kichThuocRepository,
            KieuDangRepository kieuDangRepository,
            MauSacRepository mauSacRepository,
            ChatLieuRepository chatLieuRepository,
            DatabaseIdentityService databaseIdentityService) {
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.kichThuocRepository = kichThuocRepository;
        this.kieuDangRepository = kieuDangRepository;
        this.mauSacRepository = mauSacRepository;
        this.chatLieuRepository = chatLieuRepository;
        this.databaseIdentityService = databaseIdentityService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "idSanPham", required = false) Integer idSanPham,
            @RequestParam(name = "idKichThuoc", required = false) Integer idKichThuoc,
            @RequestParam(name = "idMauSac", required = false) Integer idMauSac,
            @RequestParam(name = "idKieuDang", required = false) Integer idKieuDang,
            @RequestParam(name = "trangThai", required = false) Boolean trangThai,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        Page<SanPhamChiTiet> variantPage = sanPhamChiTietRepository.findForAdmin(
                StringUtils.hasText(trimmedKeyword) ? trimmedKeyword : null,
                idSanPham,
                idKichThuoc,
                idMauSac,
                idKieuDang,
                trangThai,
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by(Sort.Direction.DESC, "id")));

        List<SanPhamChiTiet> variants = variantPage.getContent();
        model.addAttribute("sanPhamChiTiets", variants);
        model.addAttribute("highTopVariants", variants.stream().filter(this::isHighTopVariant).toList());
        model.addAttribute("lowTopVariants", variants.stream().filter(this::isLowTopVariant).toList());
        model.addAttribute("otherStyleVariants", variants.stream()
                .filter(variant -> !isHighTopVariant(variant) && !isLowTopVariant(variant)).toList());
        model.addAttribute("variantPage", variantPage);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("idSanPham", idSanPham);
        model.addAttribute("idKichThuoc", idKichThuoc);
        model.addAttribute("idMauSac", idMauSac);
        model.addAttribute("idKieuDang", idKieuDang);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("sanPhams", sanPhamRepository.findAllByOrderByIdDesc());
        model.addAttribute("kichThuocs", kichThuocRepository.findAllByOrderByIdDesc());
        model.addAttribute("mauSacs", mauSacRepository.findAllByOrderByIdDesc());
        model.addAttribute("kieuDangs", kieuDangRepository.findAllByOrderByIdDesc());
        model.addAttribute("isAdmin", isAdmin(userDetails));
        return "admin/san-pham-chi-tiet/index";
    }

    @GetMapping("/them")
    public String createForm(@AuthenticationPrincipal SneakerUserDetails userDetails, Model model) {
        if (!model.containsAttribute("form")) {
            SanPhamChiTietForm form = new SanPhamChiTietForm();
            form.setTrangThai(true);
            model.addAttribute("form", form);
        }
        addFormAttributes(model, userDetails, BASE_PATH + "/them", "Thêm sản phẩm chi tiết");
        return "admin/san-pham-chi-tiet/form";
    }

    @PostMapping("/them")
    public String create(
            @ModelAttribute("form") SanPhamChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        form.setId(null);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    BASE_PATH + "/them",
                    "Dữ liệu nhập không hợp lệ. Vui lòng kiểm tra lại các trường số và lựa chọn.");
        }

        SanPham sanPham = findSanPham(form.getIdSanPham());
        List<KieuDang> kieuDangs = findKieuDangs(selectedIds(form.getIdKieuDangs(), form.getIdKieuDang()));
        List<KichThuoc> kichThuocs = findKichThuocs(selectedIds(form.getIdKichThuocs(), form.getIdKichThuoc()));
        List<MauSac> mauSacs = findMauSacs(selectedIds(form.getIdMauSacs(), form.getIdMauSac()));
        ChatLieu chatLieu = findChatLieu(form.getIdChatLieu());
        String error = validate(form, sanPham, kichThuocs, mauSacs, chatLieu);
        if (error == null && kieuDangs.isEmpty()) {
            error = "Vui lòng chọn ít nhất một kiểu dáng.";
        }
        if (error == null && kieuDangs.stream().anyMatch(kieuDang -> !Boolean.TRUE.equals(kieuDang.getTrangThai()))) {
            error = "Kiểu dáng đã ngừng hoạt động, không thể chọn.";
        }
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/them", error);
        }

        int createdCount = createMissingVariants(sanPham, kichThuocs, mauSacs, kieuDangs, chatLieu, form);
        if (createdCount == 0) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/them",
                    "Sản phẩm chi tiết với size, màu sắc và kiểu dáng này đã tồn tại.");
        }
        redirectAttributes.addFlashAttribute("success", "Thêm sản phẩm chi tiết thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(
            @PathVariable Integer id,
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(id).orElse(null);
        if (sanPhamChiTiet == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm chi tiết.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(sanPhamChiTiet));
        }
        addFormAttributes(model, userDetails, BASE_PATH + "/" + id + "/sua", "Cập nhật sản phẩm chi tiết");
        return "admin/san-pham-chi-tiet/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") SanPhamChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(id).orElse(null);
        if (sanPhamChiTiet == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm chi tiết.");
            return "redirect:" + BASE_PATH;
        }

        form.setId(id);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    BASE_PATH + "/" + id + "/sua",
                    "Dữ liệu nhập không hợp lệ. Vui lòng kiểm tra lại các trường số và lựa chọn.");
        }

        SanPham sanPham = findSanPham(form.getIdSanPham());
        List<KieuDang> kieuDangs = findKieuDangs(selectedIds(form.getIdKieuDangs(), form.getIdKieuDang()));
        List<KichThuoc> kichThuocs = findKichThuocs(selectedIds(form.getIdKichThuocs(), form.getIdKichThuoc()));
        List<MauSac> mauSacs = findMauSacs(selectedIds(form.getIdMauSacs(), form.getIdMauSac()));
        ChatLieu chatLieu = findChatLieu(form.getIdChatLieu());
        String error = validate(form, sanPham, kichThuocs, mauSacs, chatLieu);
        if (error == null && kieuDangs.isEmpty()) {
            error = "Vui lòng chọn ít nhất một kiểu dáng.";
        }
        if (error == null && kieuDangs.stream().anyMatch(kieuDang -> !Boolean.TRUE.equals(kieuDang.getTrangThai()))) {
            error = "Kiểu dáng đã ngừng hoạt động, không thể chọn.";
        }
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua", error);
        }

        KichThuoc kichThuoc = selectPrimaryKichThuoc(kichThuocs, sanPhamChiTiet.getKichThuoc());
        MauSac mauSac = selectPrimaryMauSac(mauSacs, sanPhamChiTiet.getMauSac());
        KieuDang kieuDang = selectPrimaryKieuDang(kieuDangs, sanPhamChiTiet.getKieuDang());
        if (sanPhamChiTietRepository.existsBySanPhamAndKichThuocAndMauSacAndKieuDangAndIdNot(
                sanPham, kichThuoc, mauSac, kieuDang, id)) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua",
                    "To hop size va mau sac nay da ton tai.");
        }
        applyForm(sanPhamChiTiet, form, sanPham, kichThuoc, mauSac, kieuDang, chatLieu);
        sanPhamChiTietRepository.save(sanPhamChiTiet);
        createMissingVariants(sanPham, kichThuocs, mauSacs, kieuDangs, chatLieu, form);
        redirectAttributes.addFlashAttribute("success", "Cập nhật sản phẩm chi tiết thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(id).orElse(null);
        if (sanPhamChiTiet == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm chi tiết.");
            return "redirect:" + BASE_PATH;
        }

        try {
            sanPhamChiTietRepository.delete(sanPhamChiTiet);
            databaseIdentityService.keepNextIdentityAfterDeletedId("san_pham_chi_tiet", "id_spct", id);
            redirectAttributes.addFlashAttribute("success", "Xóa sản phẩm chi tiết thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa sản phẩm chi tiết vì đang có giỏ hàng hoặc hóa đơn liên quan.");
        }
        return "redirect:" + BASE_PATH;
    }

    private void applyForm(
            SanPhamChiTiet sanPhamChiTiet,
            SanPhamChiTietForm form,
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac,
            KieuDang kieuDang,
            ChatLieu chatLieu) {
        sanPhamChiTiet.setSanPham(sanPham);
        sanPhamChiTiet.setKichThuoc(kichThuoc);
        sanPhamChiTiet.setMauSac(mauSac);
        sanPhamChiTiet.setKieuDang(kieuDang);
        sanPhamChiTiet.setChatLieu(chatLieu);
        sanPhamChiTiet.setSoLuong(form.getSoLuong());
        sanPhamChiTiet.setGiaBan(calculateVariantPrice(form.getGiaBan(), kieuDang));
        sanPhamChiTiet.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
    }

    private SanPhamChiTietForm toForm(SanPhamChiTiet sanPhamChiTiet) {
        SanPhamChiTietForm form = new SanPhamChiTietForm();
        form.setId(sanPhamChiTiet.getId());
        form.setIdSanPham(sanPhamChiTiet.getSanPham() == null ? null : sanPhamChiTiet.getSanPham().getId());
        form.setIdKichThuoc(sanPhamChiTiet.getKichThuoc() == null ? null : sanPhamChiTiet.getKichThuoc().getId());
        form.setIdMauSac(sanPhamChiTiet.getMauSac() == null ? null : sanPhamChiTiet.getMauSac().getId());
        form.setIdKieuDang(sanPhamChiTiet.getKieuDang() == null ? null : sanPhamChiTiet.getKieuDang().getId());
        form.setIdChatLieu(sanPhamChiTiet.getChatLieu() == null ? null : sanPhamChiTiet.getChatLieu().getId());
        form.setIdKieuDangs(sanPhamChiTiet.getKieuDang() == null
                ? List.of() : List.of(sanPhamChiTiet.getKieuDang().getId()));
        form.setIdKichThuocs(sanPhamChiTiet.getKichThuoc() == null
                ? List.of() : List.of(sanPhamChiTiet.getKichThuoc().getId()));
        form.setIdMauSacs(sanPhamChiTiet.getMauSac() == null
                ? List.of() : List.of(sanPhamChiTiet.getMauSac().getId()));
        form.setSoLuong(sanPhamChiTiet.getSoLuong());
        form.setGiaBan(calculateBasePrice(sanPhamChiTiet.getGiaBan(), sanPhamChiTiet.getKieuDang()));
        form.setTrangThai(sanPhamChiTiet.getTrangThai());
        return form;
    }

    private void addFormAttributes(
            Model model, SneakerUserDetails userDetails, String formAction, String pageTitle) {
        model.addAttribute("sanPhams", sanPhamRepository.findAllByOrderByIdDesc());
        model.addAttribute("kichThuocs", kichThuocRepository.findAllByOrderByIdDesc());
        model.addAttribute("mauSacs", mauSacRepository.findAllByOrderByIdDesc());
        model.addAttribute("kieuDangs", kieuDangRepository.findAllByOrderByIdDesc());
        model.addAttribute("materials", chatLieuRepository.findAllByTrangThaiTrueOrderByTenChatLieuAsc());
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("isAdmin", isAdmin(userDetails));
    }

    private boolean isAdmin(SneakerUserDetails userDetails) {
        return userDetails != null && "ADMIN".equals(userDetails.getRoleCode());
    }

    private String redirectWithFormError(
            SanPhamChiTietForm form,
            RedirectAttributes redirectAttributes,
            String redirectPath,
            String message) {
        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("form", form);
        return "redirect:" + redirectPath;
    }

    private SanPham findSanPham(Integer idSanPham) {
        return idSanPham == null ? null : sanPhamRepository.findById(idSanPham).orElse(null);
    }

    private List<Integer> selectedIds(List<Integer> selectedIds, Integer legacyId) {
        LinkedHashSet<Integer> ids = new LinkedHashSet<>();
        if (selectedIds != null) {
            selectedIds.stream().filter(java.util.Objects::nonNull).forEach(ids::add);
        }
        if (ids.isEmpty() && legacyId != null) {
            ids.add(legacyId);
        }
        return new ArrayList<>(ids);
    }

    private List<KichThuoc> findKichThuocs(List<Integer> ids) {
        return ids.stream().map(id -> kichThuocRepository.findById(id).orElse(null))
                .filter(java.util.Objects::nonNull).toList();
    }

    private List<MauSac> findMauSacs(List<Integer> ids) {
        return ids.stream().map(id -> mauSacRepository.findById(id).orElse(null))
                .filter(java.util.Objects::nonNull).toList();
    }

    private List<KieuDang> findKieuDangs(List<Integer> ids) {
        return ids.stream().map(id -> kieuDangRepository.findById(id).orElse(null))
                .filter(java.util.Objects::nonNull).toList();
    }

    private ChatLieu findChatLieu(Integer idChatLieu) {
        return idChatLieu == null ? null : chatLieuRepository.findById(idChatLieu).orElse(null);
    }

    private KichThuoc selectPrimaryKichThuoc(List<KichThuoc> selected, KichThuoc existing) {
        return selected.stream()
                .filter(kichThuoc -> existing != null && kichThuoc.getId().equals(existing.getId()))
                .findFirst()
                .orElse(selected.get(0));
    }

    private MauSac selectPrimaryMauSac(List<MauSac> selected, MauSac existing) {
        return selected.stream()
                .filter(mauSac -> existing != null && mauSac.getId().equals(existing.getId()))
                .findFirst()
                .orElse(selected.get(0));
    }

    private KieuDang selectPrimaryKieuDang(List<KieuDang> selected, KieuDang existing) {
        return selected.stream()
                .filter(kieuDang -> existing != null && kieuDang.getId().equals(existing.getId()))
                .findFirst()
                .orElse(selected.get(0));
    }

    private int createMissingVariants(
            SanPham sanPham,
            List<KichThuoc> kichThuocs,
            List<MauSac> mauSacs,
            List<KieuDang> kieuDangs,
            ChatLieu chatLieu,
            SanPhamChiTietForm form) {
        int createdCount = 0;
        for (KichThuoc kichThuoc : kichThuocs) {
            for (MauSac mauSac : mauSacs) {
                for (KieuDang kieuDang : kieuDangs) {
                    if (sanPhamChiTietRepository.existsBySanPhamAndKichThuocAndMauSacAndKieuDang(
                            sanPham, kichThuoc, mauSac, kieuDang)) {
                        continue;
                    }
                    SanPhamChiTiet variant = new SanPhamChiTiet();
                    applyForm(variant, form, sanPham, kichThuoc, mauSac, kieuDang, chatLieu);
                    sanPhamChiTietRepository.save(variant);
                    createdCount++;
                }
            }
        }
        return createdCount;
    }

    private BigDecimal calculateVariantPrice(BigDecimal basePrice, KieuDang kieuDang) {
        if (basePrice == null) {
            return null;
        }
        return isHighTopStyle(kieuDang) ? basePrice.add(HIGH_TOP_STYLE_SURCHARGE) : basePrice;
    }

    private BigDecimal calculateBasePrice(BigDecimal variantPrice, KieuDang kieuDang) {
        if (variantPrice == null) {
            return null;
        }
        return isHighTopStyle(kieuDang)
                ? variantPrice.subtract(HIGH_TOP_STYLE_SURCHARGE).max(BigDecimal.ZERO)
                : variantPrice;
    }

    private boolean isHighTopVariant(SanPhamChiTiet variant) {
        return variant != null && isHighTopStyle(variant.getKieuDang());
    }

    private boolean isLowTopVariant(SanPhamChiTiet variant) {
        return variant != null && isStyleNamed(variant.getKieuDang(), "co thap");
    }

    private boolean isHighTopStyle(KieuDang kieuDang) {
        return isStyleNamed(kieuDang, "co cao");
    }

    private boolean isStyleNamed(KieuDang kieuDang, String expectedName) {
        if (kieuDang == null || !StringUtils.hasText(kieuDang.getTenKieuDang())) {
            return false;
        }
        String normalizedName = Normalizer.normalize(kieuDang.getTenKieuDang(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
        return normalizedName.contains(expectedName);
    }

    private String validate(
            SanPhamChiTietForm form,
            SanPham sanPham,
            List<KichThuoc> kichThuocs,
            List<MauSac> mauSacs,
            ChatLieu chatLieu) {
        if (kichThuocs.isEmpty()) {
            return "Vui long chon it nhat mot size.";
        }
        if (mauSacs.isEmpty()) {
            return "Vui long chon it nhat mot mau sac.";
        }
        KichThuoc kichThuoc = kichThuocs.get(0);
        MauSac mauSac = mauSacs.get(0);
        if (sanPham == null) {
            return "Vui lòng chọn sản phẩm.";
        }
        if (!Boolean.TRUE.equals(sanPham.getTrangThai())) {
            return "Sản phẩm đã ngừng hoạt động, không thể chọn.";
        }
        if (kichThuoc == null) {
            return "Vui lòng chọn size.";
        }
        if (!Boolean.TRUE.equals(kichThuoc.getTrangThai())) {
            return "Size đã ngừng hoạt động, không thể chọn.";
        }
        if (mauSac == null) {
            return "Vui lòng chọn màu sắc.";
        }
        if (!Boolean.TRUE.equals(mauSac.getTrangThai())) {
            return "Màu sắc đã ngừng hoạt động, không thể chọn.";
        }
        if (chatLieu == null) {
            return "Vui lòng chọn chất liệu.";
        }
        if (!chatLieu.isDangHoatDong()) {
            return "Chất liệu đã ngừng hoạt động, không thể chọn.";
        }
        if (form.getSoLuong() == null) {
            return "Số lượng không được để trống.";
        }
        if (form.getSoLuong() < 0) {
            return "Số lượng không được nhỏ hơn 0.";
        }
        if (form.getSoLuong() > MAX_QUANTITY) {
            return "Số lượng không được vượt quá 1,000,000.";
        }
        if (form.getGiaBan() == null) {
            return "Giá bán không được để trống.";
        }
        if (form.getGiaBan().compareTo(BigDecimal.ZERO) <= 0) {
            return "Giá bán phải lớn hơn 0.";
        }
        if (sanPham.getGiaGoc() != null && form.getGiaBan().compareTo(sanPham.getGiaGoc()) <= 0) {
            return "Giá bán phải cao hơn giá gốc.";
        }
        if (form.getGiaBan().compareTo(MAX_PRICE) > 0) {
            return "Giá bán không được vượt quá 9,999,999,999,999,999.99.";
        }
        if (form.getGiaBan().stripTrailingZeros().scale() > 2) {
            return "Giá bán chỉ được tối đa 2 chữ số thập phân.";
        }

        boolean duplicated = false;
        if (duplicated) {
            return "Sản phẩm chi tiết với size và màu sắc này đã tồn tại.";
        }
        return null;
    }
}
