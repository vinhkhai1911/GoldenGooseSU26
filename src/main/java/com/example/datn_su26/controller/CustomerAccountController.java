package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.CustomerRegistrationForm;
import com.example.datn_su26.dto.ForgotPasswordForm;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mua-hang")
public class CustomerAccountController {

    private static final String CUSTOMER_ROLE = "KHACH_HANG";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerAccountController(
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/dang-ky")
    public String registerForm(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request,
            Model model) {
        if (isCustomer(userDetails)) {
            return redirectToShopping(request, "/khach-hang");
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new CustomerRegistrationForm());
        }
        return "auth/register";
    }

    @PostMapping("/dang-ky")
    public String register(
            @ModelAttribute("form") CustomerRegistrationForm form,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        normalizeRegistrationForm(form);
        String error = validateRegistration(form);
        if (error != null) {
            model.addAttribute("error", error);
            form.setMatKhau(null);
            form.setXacNhanMatKhau(null);
            return "auth/register";
        }

        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateCustomerRole());
        nguoiDung.setHoTen(form.getHoTen());
        nguoiDung.setEmail(form.getEmail());
        nguoiDung.setMatKhau(passwordEncoder.encode(form.getMatKhau()));
        nguoiDung.setTrangThai(true);
        nguoiDungRepository.save(nguoiDung);

        redirectAttributes.addAttribute("registered", "true");
        return redirectToShopping(request, "/dang-nhap");
    }

    @GetMapping("/quen-mat-khau")
    public String forgotPasswordForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ForgotPasswordForm());
        }
        return "auth/forgot-password";
    }

    @PostMapping("/quen-mat-khau")
    public String resetPassword(
            @ModelAttribute("form") ForgotPasswordForm form,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        normalizeForgotPasswordForm(form);
        Optional<NguoiDung> account = nguoiDungRepository.findByEmailIgnoreCase(form.getEmail());
        String error = validateForgotPassword(form, account);
        if (error != null) {
            model.addAttribute("error", error);
            form.setMatKhauMoi(null);
            form.setXacNhanMatKhau(null);
            return "auth/forgot-password";
        }

        NguoiDung nguoiDung = account.orElseThrow();
        nguoiDung.setMatKhau(passwordEncoder.encode(form.getMatKhauMoi()));
        nguoiDungRepository.save(nguoiDung);

        redirectAttributes.addAttribute("reset", "true");
        return redirectToShopping(request, "/dang-nhap");
    }

    @ModelAttribute("clientKey")
    public String clientKey(HttpServletRequest request) {
        return ShoppingClientContext.resolveClientKey(request);
    }

    private void normalizeRegistrationForm(CustomerRegistrationForm form) {
        form.setHoTen(StringUtils.trimWhitespace(form.getHoTen()));
        form.setEmail(normalizeEmail(form.getEmail()));
        form.setMatKhau(StringUtils.trimWhitespace(form.getMatKhau()));
        form.setXacNhanMatKhau(StringUtils.trimWhitespace(form.getXacNhanMatKhau()));
    }

    private void normalizeForgotPasswordForm(ForgotPasswordForm form) {
        form.setEmail(normalizeEmail(form.getEmail()));
        form.setMatKhauMoi(StringUtils.trimWhitespace(form.getMatKhauMoi()));
        form.setXacNhanMatKhau(StringUtils.trimWhitespace(form.getXacNhanMatKhau()));
    }

    private String validateRegistration(CustomerRegistrationForm form) {
        String commonError = validateCommonAccountFields(
                form.getHoTen(),
                form.getEmail(),
                form.getMatKhau(),
                form.getXacNhanMatKhau());
        if (commonError != null) {
            return commonError;
        }
        if (nguoiDungRepository.findByEmailIgnoreCase(form.getEmail()).isPresent()) {
            return "Email này đã được đăng ký.";
        }
        return null;
    }

    private String validateForgotPassword(ForgotPasswordForm form, Optional<NguoiDung> account) {
        if (!StringUtils.hasText(form.getEmail())) {
            return "Email không được để trống.";
        }
        if (!isValidEmail(form.getEmail())) {
            return "Email không đúng định dạng.";
        }
        String passwordError = validatePassword(form.getMatKhauMoi(), form.getXacNhanMatKhau());
        if (passwordError != null) {
            return passwordError;
        }
        if (account.isEmpty()) {
            return "Không tìm thấy tài khoản khách hàng với email này.";
        }
        NguoiDung nguoiDung = account.get();
        if (!isCustomer(nguoiDung)) {
            return "Email này không phải tài khoản khách hàng.";
        }
        if (!nguoiDung.isDangHoatDong()) {
            return "Tài khoản đã bị khóa, không thể đổi mật khẩu.";
        }
        return null;
    }

    private String validateCommonAccountFields(String hoTen, String email, String password, String confirmPassword) {
        if (!StringUtils.hasText(hoTen)) {
            return "Họ tên không được để trống.";
        }
        if (hoTen.length() < 2 || hoTen.length() > 150) {
            return "Họ tên phải từ 2 đến 150 ký tự.";
        }
        if (!StringUtils.hasText(email)) {
            return "Email không được để trống.";
        }
        if (email.length() > 150) {
            return "Email không được vượt quá 150 ký tự.";
        }
        if (!isValidEmail(email)) {
            return "Email không đúng định dạng.";
        }
        return validatePassword(password, confirmPassword);
    }

    private String validatePassword(String password, String confirmPassword) {
        if (!StringUtils.hasText(password)) {
            return "Mật khẩu không được để trống.";
        }
        if (password.length() < 6 || password.length() > 50) {
            return "Mật khẩu phải từ 6 đến 50 ký tự.";
        }
        if (!password.equals(confirmPassword)) {
            return "Xác nhận mật khẩu không khớp.";
        }
        return null;
    }

    private boolean isValidEmail(String email) {
        return StringUtils.hasText(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    private String normalizeEmail(String email) {
        String trimmedEmail = StringUtils.trimWhitespace(email);
        return trimmedEmail == null ? null : trimmedEmail.toLowerCase(Locale.ROOT);
    }

    private VaiTro findOrCreateCustomerRole() {
        return vaiTroRepository.findAll().stream()
                .filter(vaiTro -> CUSTOMER_ROLE.equals(normalizeRole(vaiTro.getTenVaiTro())))
                .findFirst()
                .orElseGet(() -> {
                    VaiTro vaiTro = new VaiTro();
                    vaiTro.setTenVaiTro("KHÁCH HÀNG");
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                });
    }

    private boolean isCustomer(SneakerUserDetails userDetails) {
        return userDetails != null && CUSTOMER_ROLE.equals(userDetails.getRoleCode());
    }

    private boolean isCustomer(NguoiDung nguoiDung) {
        return nguoiDung.getVaiTro() != null
                && CUSTOMER_ROLE.equals(normalizeRole(nguoiDung.getVaiTro().getTenVaiTro()));
    }

    private String redirectToShopping(HttpServletRequest request, String path) {
        return "redirect:" + ShoppingClientContext.appendClientKey(request, path);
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
