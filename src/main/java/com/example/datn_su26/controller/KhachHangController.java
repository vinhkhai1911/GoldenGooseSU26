package com.example.datn_su26.controller;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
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

    private static final String BASE_PATH = "/admin/khach-hang";
    private static final String CUSTOMER_ROLE = "KHACH_HANG";

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final DatabaseIdentityService databaseIdentityService;

    public KhachHangController(
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            DatabaseIdentityService databaseIdentityService) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.databaseIdentityService = databaseIdentityService;
    }

    @GetMapping
    public String index(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        VaiTro customerRole = findOrCreateCustomerRole();
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<NguoiDung> khachHangs = StringUtils.hasText(trimmedKeyword)
                ? nguoiDungRepository.searchByVaiTroAndKeyword(customerRole, trimmedKeyword)
                : nguoiDungRepository.findByVaiTroOrderByIdDesc(customerRole);

        model.addAttribute("khachHangs", khachHangs);
        model.addAttribute("keyword", trimmedKeyword);
        return "admin/khach-hang/index";
    }

    @PostMapping("/{id}/khoa")
    public String lock(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        return updateStatus(id, false, "Khóa tài khoản khách hàng thành công.", redirectAttributes);
    }

    @PostMapping("/{id}/mo-khoa")
    public String unlock(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        return updateStatus(id, true, "Khôi phục tài khoản khách hàng thành công.", redirectAttributes);
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        NguoiDung khachHang = findCustomer(id);
        if (khachHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy khách hàng.");
            return "redirect:" + BASE_PATH;
        }

        try {
            nguoiDungRepository.delete(khachHang);
            databaseIdentityService.keepNextIdentityAfterDeletedId("nguoi_dung", "id_nguoi_dung", id);
            redirectAttributes.addFlashAttribute("success", "Xóa khách hàng thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa khách hàng vì đang có giỏ hàng, hóa đơn, địa chỉ hoặc dữ liệu liên quan.");
        }
        return "redirect:" + BASE_PATH;
    }

    private String updateStatus(
            Integer id,
            boolean trangThai,
            String successMessage,
            RedirectAttributes redirectAttributes) {
        NguoiDung khachHang = findCustomer(id);
        if (khachHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy khách hàng.");
            return "redirect:" + BASE_PATH;
        }

        khachHang.setTrangThai(trangThai);
        nguoiDungRepository.save(khachHang);
        redirectAttributes.addFlashAttribute("success", successMessage);
        return "redirect:" + BASE_PATH;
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
