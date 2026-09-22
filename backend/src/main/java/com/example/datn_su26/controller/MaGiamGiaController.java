package com.example.datn_su26.controller;

import com.example.datn_su26.dto.MaGiamGiaForm;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.service.ExpiredVoucherDeletionService;
import com.example.datn_su26.service.PersonalVoucherEmailService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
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
    private static final BigDecimal MAX_MONEY_VALUE = new BigDecimal("9999999999999999.99");

    private final MaGiamGiaRepository maGiamGiaRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final ExpiredVoucherDeletionService expiredVoucherDeletionService;
    private final PersonalVoucherEmailService personalVoucherEmailService;

    public MaGiamGiaController(
            MaGiamGiaRepository maGiamGiaRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            NguoiDungRepository nguoiDungRepository,
            ExpiredVoucherDeletionService expiredVoucherDeletionService,
            PersonalVoucherEmailService personalVoucherEmailService) {
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.expiredVoucherDeletionService = expiredVoucherDeletionService;
        this.personalVoucherEmailService = personalVoucherEmailService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "ngayBatDau", required = false) String ngayBatDau,
            @RequestParam(name = "ngayKetThuc", required = false) String ngayKetThuc,
            @RequestParam(name = "trangThai", required = false) String trangThai,
            Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        LocalDate tuNgay = parseDate(ngayBatDau);
        LocalDate denNgay = parseDate(ngayKetThuc);
        List<MaGiamGia> list = maGiamGiaRepository.findAllByOrderByIdDesc().stream()
                .filter(discount -> matchesKeyword(discount, trimmedKeyword))
                .filter(discount -> tuNgay == null || (discount.getNgayBatDau() != null
                        && !discount.getNgayBatDau().toLocalDate().isBefore(tuNgay)))
                .filter(discount -> denNgay == null || (discount.getNgayKetThuc() != null
                        && !discount.getNgayKetThuc().toLocalDate().isAfter(denNgay)))
                .filter(discount -> matchesStatus(discount, trangThai))
                .toList();

        model.addAttribute("maGiamGias", list);
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("ngayBatDau", ngayBatDau);
        model.addAttribute("ngayKetThuc", ngayKetThuc);
        model.addAttribute("trangThai", trangThai);
        return "admin/ma-giam-gia/index";
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            MaGiamGiaForm form = new MaGiamGiaForm();
            form.setTrangThai(true);
            model.addAttribute("form", form);
        }
        model.addAttribute("formAction", BASE_PATH + "/them");
        addVariantAttributes(model);
        model.addAttribute("pageTitle", "Thêm mã giảm giá mới");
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
        int sentEmailCount = entity.isMaCaNhan()
                ? personalVoucherEmailService.sendPersonalVoucher(entity, entity.getKhachHangs())
                : 0;
        String message = "Thêm mã giảm giá thành công.";
        if (entity.isMaCaNhan()) {
            message += sentEmailCount > 0
                    ? " Đã gửi email mã giảm giá tới " + sentEmailCount + " khách hàng."
                    : " Mã cá nhân đã lưu; chưa gửi được email (kiểm tra cấu hình SMTP).";
        }
        redirectAttributes.addFlashAttribute("success", message);
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        MaGiamGia entity = maGiamGiaRepository.findById(id).orElse(null);
        if (entity == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã giảm giá.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", entityToForm(entity));
        }
        model.addAttribute("formAction", BASE_PATH + "/" + id + "/sua");
        addVariantAttributes(model);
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
        int sentEmailCount = entity.isMaCaNhan()
                ? personalVoucherEmailService.sendPersonalVoucher(entity, entity.getKhachHangs())
                : 0;
        String message = "Cập nhật mã giảm giá thành công.";
        if (entity.isMaCaNhan()) {
            message += sentEmailCount > 0
                    ? " Đã gửi email mã giảm giá tới " + sentEmailCount + " khách hàng."
                    : " Mã cá nhân đã lưu; chưa gửi được email (kiểm tra cấu hình SMTP).";
        }
        redirectAttributes.addFlashAttribute("success", message);
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        MaGiamGia entity = maGiamGiaRepository.findById(id).orElse(null);
        if (entity == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã giảm giá.");
            return "redirect:" + BASE_PATH;
        }

        if (entity.isHetHan()) {
            expiredVoucherDeletionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Đã xóa mã giảm giá hết hạn, kể cả dữ liệu sử dụng cũ.");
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

    private void applyFormToEntity(MaGiamGiaForm form, MaGiamGia entity) {
        entity.setMaCode(form.getMaCode().trim().toUpperCase());
        entity.setTenGiamGia(StringUtils.hasText(form.getTenGiamGia())
                ? form.getTenGiamGia().trim()
                : entity.getMaCode());
        entity.setLoaiMa(form.getLoaiMa());
        entity.setKieuGiamGia(form.getKieuGiamGia());
        entity.setPhamViApDung(form.getPhamViApDung());
        entity.setGiaTriGiam(form.getGiaTriGiam());
        entity.setGiaTriGiamToiDa("PERCENT".equals(form.getKieuGiamGia())
                ? form.getGiaTriGiamToiDa()
                : null);
        entity.setGiaTriToiThieu(form.getGiaTriToiThieu());
        entity.setSoLuong(form.getSoLuong());
        entity.setNgayBatDau(parseDateTime(form.getNgayBatDau()));
        entity.setNgayKetThuc(parseDateTime(form.getNgayKetThuc()));
        entity.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        Set<SanPhamChiTiet> variants = new LinkedHashSet<>();
        if ("SAN_PHAM".equalsIgnoreCase(form.getPhamViApDung()) && form.getIdSanPhamChiTiets() != null) {
            for (Integer variantId : form.getIdSanPhamChiTiets()) {
                sanPhamChiTietRepository.findById(variantId)
                        .filter(this::isActiveVariant)
                        .ifPresent(variants::add);
            }
        }
        entity.setSanPhamChiTiets(variants);
        Set<NguoiDung> customers = new LinkedHashSet<>();
        if ("CA_NHAN".equalsIgnoreCase(form.getLoaiMa()) && form.getIdKhachHangs() != null) {
            for (Integer customerId : form.getIdKhachHangs()) {
                nguoiDungRepository.findById(customerId)
                        .filter(this::isActiveCustomer)
                        .ifPresent(customers::add);
            }
        }
        entity.setKhachHangs(customers);
    }

    private MaGiamGiaForm entityToForm(MaGiamGia entity) {
        MaGiamGiaForm form = new MaGiamGiaForm();
        form.setId(entity.getId());
        form.setTenGiamGia(entity.getTenHienThi());
        form.setLoaiMa(entity.getLoaiMa());
        form.setMaCode(entity.getMaCode());
        form.setKieuGiamGia(entity.getKieuGiamGia());
        form.setPhamViApDung(entity.getPhamViApDung());
        form.setGiaTriGiam(entity.getGiaTriGiam());
        form.setGiaTriGiamToiDa(entity.getGiaTriGiamToiDa());
        form.setGiaTriToiThieu(entity.getGiaTriToiThieu());
        form.setSoLuong(entity.getSoLuong());
        form.setTrangThai(entity.getTrangThai());
        form.setIdSanPhamChiTiets(entity.getSanPhamChiTiets().stream()
                .map(SanPhamChiTiet::getId)
                .collect(java.util.stream.Collectors.toSet()));
        form.setIdKhachHangs(entity.getKhachHangs().stream()
                .map(NguoiDung::getId)
                .collect(java.util.stream.Collectors.toSet()));
        if (entity.getNgayBatDau() != null) {
            form.setNgayBatDau(entity.getNgayBatDau().format(DT_FORMATTER));
        }
        if (entity.getNgayKetThuc() != null) {
            form.setNgayKetThuc(entity.getNgayKetThuc().format(DT_FORMATTER));
        }
        return form;
    }

    private void addVariantAttributes(Model model) {
        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findAllByOrderByIdDesc().stream()
                .filter(this::isActiveVariant)
                .toList();
        model.addAttribute("sanPhamChiTiets", variants);
        model.addAttribute("discountProducts", variants.stream()
                .filter(variant -> variant.getSanPham() != null)
                .collect(Collectors.toMap(variant -> variant.getSanPham().getId(),
                        SanPhamChiTiet::getSanPham, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("discountStyles", variants.stream()
                .filter(variant -> variant.getKieuDang() != null)
                .collect(Collectors.toMap(variant -> variant.getKieuDang().getId(),
                        SanPhamChiTiet::getKieuDang, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("discountColors", variants.stream()
                .filter(variant -> variant.getMauSac() != null)
                .collect(Collectors.toMap(variant -> variant.getMauSac().getId(),
                        SanPhamChiTiet::getMauSac, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("discountSizes", variants.stream()
                .filter(variant -> variant.getKichThuoc() != null)
                .collect(Collectors.toMap(variant -> variant.getKichThuoc().getId(),
                        SanPhamChiTiet::getKichThuoc, (first, ignored) -> first, LinkedHashMap::new)).values());
        model.addAttribute("discountCustomers", nguoiDungRepository.findAll().stream()
                .filter(this::isActiveCustomer)
                .toList());
    }

    private boolean isActiveVariant(SanPhamChiTiet variant) {
        return variant != null
                && variant.isDangHoatDong()
                && variant.getSanPham() != null
                && variant.getSanPham().isDangHoatDong();
    }

    private boolean isActiveCustomer(NguoiDung user) {
        return user != null && user.isDangHoatDong() && user.getVaiTro() != null
                && user.getVaiTro().getTenVaiTro() != null
                && "KHACH_HANG".equals(normalizeRole(user.getVaiTro().getTenVaiTro()));
    }

    private String normalizeRole(String roleName) {
        if (roleName == null) {
            return "";
        }
        String normalized = Normalizer.normalize(roleName, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String compact = normalized.replace("_", "");
        return "KHACHHANG".equals(compact) || "CUSTOMER".equals(compact)
                ? "KHACH_HANG" : normalized;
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

    private LocalDate parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private boolean matchesKeyword(MaGiamGia discount, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        String normalizedKeyword = keyword.toLowerCase();
        return discount.getMaCode() != null && discount.getMaCode().toLowerCase().contains(normalizedKeyword);
    }

    private boolean matchesStatus(MaGiamGia discount, String status) {
        if (!StringUtils.hasText(status)) {
            return true;
        }
        return switch (status) {
            case "DANG_HOAT_DONG" -> "Đang hoạt động".equals(discount.getTrangThaiHienThi());
            case "CHUA_BAT_DAU" -> "Chưa bắt đầu".equals(discount.getTrangThaiHienThi());
            case "KET_THUC" -> "Hết hạn".equals(discount.getTrangThaiHienThi())
                    || "Hết lượt".equals(discount.getTrangThaiHienThi());
            case "NGUNG_HOAT_DONG" -> "Ngừng hoạt động".equals(discount.getTrangThaiHienThi());
            default -> true;
        };
    }

    private String validate(MaGiamGiaForm form, Integer currentId) {
        String tenGiamGia = StringUtils.trimWhitespace(form.getTenGiamGia());
        if (StringUtils.hasText(tenGiamGia) && tenGiamGia.length() > 200) {
            return "Tên giảm giá không được vượt quá 200 ký tự.";
        }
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

        if (!"CONG_KHAI".equals(form.getLoaiMa()) && !"CA_NHAN".equals(form.getLoaiMa())) {
            return "Loại mã giảm giá không hợp lệ.";
        }
        if ("CA_NHAN".equals(form.getLoaiMa())
                && (form.getIdKhachHangs() == null || form.getIdKhachHangs().isEmpty())) {
            return "Vui lòng chọn ít nhất một khách hàng cho mã cá nhân.";
        }
        if ("CA_NHAN".equals(form.getLoaiMa()) && "SAN_PHAM".equals(form.getPhamViApDung())) {
            return "Mã cá nhân chỉ áp dụng theo hóa đơn.";
        }

        String phamVi = form.getPhamViApDung();
        if (!"SAN_PHAM".equals(phamVi) && !"HOA_DON".equals(phamVi)) {
            return "Pham vi ap dung khong hop le.";
        }
        if ("SAN_PHAM".equals(phamVi)
                && (form.getIdSanPhamChiTiets() == null || form.getIdSanPhamChiTiets().isEmpty())) {
            return "Vui long chon it nhat mot bien the cho giam gia san pham.";
        }

        if (form.getGiaTriGiam() == null || form.getGiaTriGiam().compareTo(BigDecimal.ZERO) <= 0) {
            return "Giá trị giảm phải lớn hơn 0.";
        }
        String discountValueError = validateMoneyValue(form.getGiaTriGiam(), "Giá trị giảm");
        if (discountValueError != null) {
            return discountValueError;
        }
        if ("PERCENT".equals(kieuGiam) && form.getGiaTriGiam().compareTo(new BigDecimal("100")) > 0) {
            return "Giá trị giảm theo phần trăm không được vượt quá 100%.";
        }

        if (form.getGiaTriGiamToiDa() != null && form.getGiaTriGiamToiDa().compareTo(BigDecimal.ZERO) < 0) {
            return "Giá trị giảm tối đa không được âm.";
        }
        String maximumDiscountError = validateMoneyValue(form.getGiaTriGiamToiDa(), "Giá trị giảm tối đa");
        if (maximumDiscountError != null) {
            return maximumDiscountError;
        }
        if (form.getGiaTriToiThieu() != null && form.getGiaTriToiThieu().compareTo(BigDecimal.ZERO) < 0) {
            return "Giá trị đơn tối thiểu không được âm.";
        }
        String minimumOrderError = validateMoneyValue(form.getGiaTriToiThieu(), "Giá trị đơn tối thiểu");
        if (minimumOrderError != null) {
            return minimumOrderError;
        }

        if (form.getSoLuong() == null || form.getSoLuong() <= 0) {
            return "Số lượng phải lớn hơn 0.";
        }

        LocalDateTime batDau = parseDateTime(form.getNgayBatDau());
        LocalDateTime ketThuc = parseDateTime(form.getNgayKetThuc());
        if (batDau == null) {
            return "Ngày bắt đầu không được để trống hoặc sai định dạng.";
        }
        if (ketThuc == null) {
            return "Ngày kết thúc không được để trống hoặc sai định dạng.";
        }
        if (!ketThuc.isAfter(batDau)) {
            return "Ngày kết thúc phải sau ngày bắt đầu.";
        }

        return null;
    }

    private String validateMoneyValue(BigDecimal value, String label) {
        if (value == null) {
            return null;
        }
        if (value.scale() > 2) {
            return label + " chỉ được có tối đa 2 chữ số thập phân.";
        }
        if (value.compareTo(MAX_MONEY_VALUE) > 0) {
            return label + " không được vượt quá 9,999,999,999,999,999.99 đ.";
        }
        return null;
    }
}
