package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.auth.PortalSecurityContextRepository;
import com.example.datn_su26.dto.CustomerRegistrationForm;
import com.example.datn_su26.dto.ForgotPasswordForm;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9,10}$");

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordEncoder passwordEncoder;
    private final PortalSecurityContextRepository securityContextRepository;

    public CustomerAccountController(
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            PasswordEncoder passwordEncoder,
            PortalSecurityContextRepository securityContextRepository) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityContextRepository = securityContextRepository;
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
        nguoiDung.setSoDienThoai(form.getSoDienThoai());
        nguoiDung.setMatKhau(passwordEncoder.encode(form.getMatKhau()));
        nguoiDung.setTrangThai(true);
        nguoiDung.setYeuCauDatMatKhau(false);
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
        nguoiDung.setYeuCauDatMatKhau(false);
        nguoiDungRepository.save(nguoiDung);

        redirectAttributes.addAttribute("reset", "true");
        return redirectToShopping(request, "/dang-nhap");
    }

    @GetMapping("/dat-mat-khau")
    public String initialPasswordForm(
            @org.springframework.web.bind.annotation.RequestParam String email,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        Optional<NguoiDung> account = nguoiDungRepository.findByEmailIgnoreCase(normalizeEmail(email));
        if (account.isEmpty() || !isCustomer(account.get()) || !account.get().isYeuCauDatMatKhau()) {
            redirectAttributes.addAttribute("activationError", "true");
            return redirectToShopping(request, "/dang-nhap");
        }

        ForgotPasswordForm form = new ForgotPasswordForm();
        form.setEmail(account.get().getEmail());
        model.addAttribute("form", form);
        return "auth/initial-password";
    }

    @PostMapping("/dat-mat-khau")
    public String setInitialPassword(
            @ModelAttribute("form") ForgotPasswordForm form,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        normalizeForgotPasswordForm(form);
        Optional<NguoiDung> account = nguoiDungRepository.findByEmailIgnoreCase(form.getEmail());
        String error = validateInitialPassword(form, account);
        if (error != null) {
            model.addAttribute("error", error);
            form.setMatKhauMoi(null);
            form.setXacNhanMatKhau(null);
            return "auth/initial-password";
        }

        NguoiDung nguoiDung = account.orElseThrow();
        nguoiDung.setMatKhau(passwordEncoder.encode(form.getMatKhauMoi()));
        nguoiDung.setYeuCauDatMatKhau(false);
        nguoiDungRepository.save(nguoiDung);

        SneakerUserDetails userDetails = new SneakerUserDetails(nguoiDung);
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                userDetails,
                null,
                userDetails.getAuthorities());
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        securityContextRepository.saveContext(securityContext, request, response);
        return redirectToShopping(request, "/khach-hang");
    }

    @ModelAttribute("clientKey")
    public String clientKey(HttpServletRequest request) {
        return ShoppingClientContext.resolveClientKey(request);
    }

    private void normalizeRegistrationForm(CustomerRegistrationForm form) {
        form.setHoTen(StringUtils.trimWhitespace(form.getHoTen()));
        form.setEmail(normalizeEmail(form.getEmail()));
        form.setSoDienThoai(normalizePhone(form.getSoDienThoai()));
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
                form.getSoDienThoai(),
                form.getMatKhau(),
                form.getXacNhanMatKhau());
        if (commonError != null) {
            return commonError;
        }
        if (nguoiDungRepository.findBySoDienThoai(form.getSoDienThoai()).isPresent()) {
            return "Số điện thoại này đã được đăng ký.";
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

    private String validateInitialPassword(ForgotPasswordForm form, Optional<NguoiDung> account) {
        if (!StringUtils.hasText(form.getEmail()) || !isValidEmail(form.getEmail())) {
            return "Email không đúng định dạng.";
        }
        String passwordError = validatePassword(form.getMatKhauMoi(), form.getXacNhanMatKhau());
        if (passwordError != null) {
            return passwordError;
        }
        if (account.isEmpty() || !isCustomer(account.get()) || !account.get().isYeuCauDatMatKhau()) {
            return "Tài khoản này không cần thiết lập mật khẩu ban đầu.";
        }
        return null;
    }

    private String validateCommonAccountFields(
            String hoTen,
            String email,
            String soDienThoai,
            String password,
            String confirmPassword) {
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
        if (!StringUtils.hasText(soDienThoai) || !PHONE_PATTERN.matcher(soDienThoai).matches()) {
            return "Số điện thoại phải gồm 10 hoặc 11 chữ số và bắt đầu bằng 0.";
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

    private String normalizePhone(String phone) {
        String normalized = phone == null ? null : phone.replaceAll("\\s+", "");
        if (normalized != null && normalized.startsWith("+84")) {
            normalized = "0" + normalized.substring(3);
        }
        return normalized;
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
