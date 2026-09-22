package com.example.datn_su26.controller;

import com.example.datn_su26.dto.KhachHangThongTinView;
import com.example.datn_su26.dto.DiaChiKhachHangView;
import com.example.datn_su26.entity.DiaChiVanChuyen;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.DiaChiVanChuyenRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/khach-hang")
public class KhachHangController {

    private static final String CUSTOMER_ROLE = "KHACH_HANG";
    private static final int PAGE_SIZE = 10;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9,10}$");

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final DiaChiVanChuyenRepository diaChiVanChuyenRepository;
    private final PasswordEncoder passwordEncoder;

    public KhachHangController(
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            DiaChiVanChuyenRepository diaChiVanChuyenRepository,
            PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.diaChiVanChuyenRepository = diaChiVanChuyenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String index(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model) {
        VaiTro customerRole = findOrCreateCustomerRole();
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<NguoiDung> customers = StringUtils.hasText(trimmedKeyword)
                ? nguoiDungRepository.searchByVaiTroAndKeyword(customerRole, trimmedKeyword)
                : nguoiDungRepository.findByVaiTroOrderByIdDesc(customerRole);
        List<KhachHangThongTinView> allKhachHangs = customers.stream()
                .filter(NguoiDung::isDangHoatDong)
                .map(this::toView)
                .toList();

        int totalItems = allKhachHangs.size();
        int totalPages = Math.max(1, (totalItems + PAGE_SIZE - 1) / PAGE_SIZE);
        int currentPage = Math.min(Math.max(page, 1), totalPages);
        int fromIndex = Math.min((currentPage - 1) * PAGE_SIZE, totalItems);
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        model.addAttribute("khachHangs", allKhachHangs.subList(fromIndex, toIndex));
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "admin/khach-hang/index";
    }

    @GetMapping("/them")
    public String createForm() {
        return "admin/khach-hang/them";
    }

    @PostMapping("/them")
    public String create(@RequestParam String hoTen,
                         @RequestParam String soDienThoai,
                         @RequestParam String email,
                         RedirectAttributes redirectAttributes) {
        String normalizedName = StringUtils.trimWhitespace(hoTen);
        String normalizedPhone = StringUtils.trimWhitespace(soDienThoai);
        String normalizedEmail = StringUtils.trimWhitespace(email).toLowerCase(Locale.ROOT);
        String error = validateContactInformation(null, normalizedName, normalizedPhone, normalizedEmail);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/admin/khach-hang/them";
        }

        NguoiDung khachHang = new NguoiDung();
        khachHang.setVaiTro(findOrCreateCustomerRole());
        khachHang.setHoTen(normalizedName);
        khachHang.setSoDienThoai(normalizedPhone);
        khachHang.setEmail(normalizedEmail);
        khachHang.setMatKhau(passwordEncoder.encode(UUID.randomUUID().toString()));
        khachHang.setTrangThai(true);
        khachHang.setYeuCauDatMatKhau(true);
        nguoiDungRepository.save(khachHang);
        redirectAttributes.addFlashAttribute("success", "Thêm khách hàng thành công.");
        return "redirect:/admin/khach-hang";
    }

    @GetMapping("/{id}/chi-tiet")
    public String detail(@PathVariable Integer id,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        NguoiDung khachHang = findCustomer(id);
        if (khachHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy khách hàng.");
            return "redirect:/admin/khach-hang";
        }

        List<DiaChiKhachHangView> diaChis = diaChiVanChuyenRepository
                .findByNguoiDungOrderByIdDesc(khachHang).stream()
                .map(this::toAddressView)
                .toList();
        model.addAttribute("khachHang", toView(khachHang));
        model.addAttribute("diaChis", diaChis);
        return "admin/khach-hang/chi-tiet";
    }

    @PostMapping("/{id}/cap-nhat")
    public String update(@PathVariable Integer id,
                         @RequestParam String hoTen,
                         @RequestParam String soDienThoai,
                         @RequestParam String email,
                         RedirectAttributes redirectAttributes) {
        NguoiDung khachHang = findCustomer(id);
        if (khachHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy khách hàng.");
            return "redirect:/admin/khach-hang";
        }

        String normalizedName = StringUtils.trimWhitespace(hoTen);
        String normalizedPhone = StringUtils.trimWhitespace(soDienThoai);
        String normalizedEmail = StringUtils.trimWhitespace(email).toLowerCase(Locale.ROOT);
        String error = validateContactInformation(khachHang.getId(), normalizedName, normalizedPhone, normalizedEmail);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/admin/khach-hang/" + id + "/chi-tiet";
        }

        khachHang.setHoTen(normalizedName);
        khachHang.setSoDienThoai(normalizedPhone);
        khachHang.setEmail(normalizedEmail);
        nguoiDungRepository.save(khachHang);
        redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin khách hàng thành công.");
        return "redirect:/admin/khach-hang/" + id + "/chi-tiet";
    }

    /**
     * Ẩn tài khoản khỏi danh sách và vô hiệu hóa đăng nhập thay vì xóa vật lý,
     * để giữ nguyên các hóa đơn, lịch sử thanh toán và thông báo liên quan.
     */
    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        NguoiDung khachHang = findCustomer(id);
        if (khachHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy khách hàng.");
            return "redirect:/admin/khach-hang";
        }

        khachHang.setTrangThai(false);
        nguoiDungRepository.save(khachHang);
        redirectAttributes.addFlashAttribute("success", "Đã xóa khách hàng khỏi danh sách và vô hiệu hóa tài khoản.");
        return "redirect:/admin/khach-hang";
    }

    private KhachHangThongTinView toView(NguoiDung khachHang) {
        return new KhachHangThongTinView(
                khachHang.getId(),
                khachHang.getHoTen(),
                khachHang.getEmail(),
                khachHang.getSoDienThoai());
    }

    private DiaChiKhachHangView toAddressView(DiaChiVanChuyen address) {
        return new DiaChiKhachHangView(
                formatAddress(address),
                address.getSoDienThoai(),
                Boolean.TRUE.equals(address.getTrangThai()));
    }

    private NguoiDung findCustomer(Integer id) {
        if (id == null) {
            return null;
        }
        return nguoiDungRepository.findById(id)
                .filter(nguoiDung -> nguoiDung.getVaiTro() != null
                        && CUSTOMER_ROLE.equals(normalizeRole(nguoiDung.getVaiTro().getTenVaiTro())))
                .orElse(null);
    }

    private String validateContactInformation(Integer currentId, String hoTen, String soDienThoai, String email) {
        if (!StringUtils.hasText(hoTen) || hoTen.length() < 2 || hoTen.length() > 150) {
            return "Họ tên khách hàng phải từ 2 đến 150 ký tự.";
        }
        if (!StringUtils.hasText(soDienThoai) || !PHONE_PATTERN.matcher(soDienThoai).matches()) {
            return "Số điện thoại phải bắt đầu bằng 0 và gồm 10 hoặc 11 chữ số.";
        }
        if (!StringUtils.hasText(email) || email.length() > 150 || !EMAIL_PATTERN.matcher(email).matches()) {
            return "Email không đúng định dạng.";
        }

        Optional<NguoiDung> existingPhone = nguoiDungRepository.findBySoDienThoai(soDienThoai);
        if (existingPhone.isPresent() && !existingPhone.get().getId().equals(currentId)) {
            return "Số điện thoại này đã được sử dụng.";
        }
        Optional<NguoiDung> existingEmail = nguoiDungRepository.findByEmailIgnoreCase(email);
        if (existingEmail.isPresent() && !existingEmail.get().getId().equals(currentId)) {
            return "Email này đã được sử dụng.";
        }
        return null;
    }

    private String formatAddress(DiaChiVanChuyen address) {
        List<String> parts = new ArrayList<>();
        addAddressPart(parts, address.getDiaChiChiTiet());
        if (address.getXa() != null) {
            addAddressPart(parts, address.getXa().getTenXa());
            if (address.getXa().getHuyen() != null) {
                addAddressPart(parts, address.getXa().getHuyen().getTenHuyen());
                if (address.getXa().getHuyen().getTinh() != null) {
                    addAddressPart(parts, address.getXa().getHuyen().getTinh().getTenTinh());
                }
            }
        }
        return String.join(", ", parts);
    }

    private void addAddressPart(List<String> parts, String value) {
        if (StringUtils.hasText(value)) {
            parts.add(value.trim());
        }
    }

    private VaiTro findOrCreateCustomerRole() {
        return vaiTroRepository.findAll().stream()
                .filter(vaiTro -> CUSTOMER_ROLE.equals(normalizeRole(vaiTro.getTenVaiTro())))
                .findFirst()
                .map(vaiTro -> {
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                })
                .orElseGet(() -> {
                    VaiTro vaiTro = new VaiTro();
                    vaiTro.setTenVaiTro("KHÁCH HÀNG");
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                });
    }

    private String normalizeRole(String tenVaiTro) {
        if (tenVaiTro == null) {
            return "";
        }

        String normalizedRole = Normalizer.normalize(tenVaiTro, Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String compactRole = normalizedRole.replace("_", "");

        if ("KHACHHANG".equals(compactRole) || "CUSTOMER".equals(compactRole)) {
            return CUSTOMER_ROLE;
        }
        return normalizedRole;
    }
}
