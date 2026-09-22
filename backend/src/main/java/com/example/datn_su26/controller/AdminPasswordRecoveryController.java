package com.example.datn_su26.controller;

import com.example.datn_su26.dto.ForgotPasswordForm;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.repository.NguoiDungRepository;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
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
@RequestMapping("/admin/quen-mat-khau")
public class AdminPasswordRecoveryController {

    private static final String ADMIN_ROLE = "ADMIN";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminPasswordRecoveryController(
            NguoiDungRepository nguoiDungRepository,
            PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String form(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ForgotPasswordForm());
        }
        return "auth/forgot-password-admin";
    }

    @PostMapping
    public String resetPassword(
            @ModelAttribute("form") ForgotPasswordForm form,
            Model model,
            RedirectAttributes redirectAttributes) {
        normalize(form);
        Optional<NguoiDung> account = nguoiDungRepository.findByEmailIgnoreCase(form.getEmail());
        String error = validate(form, account);
        if (error != null) {
            model.addAttribute("error", error);
            form.setMatKhauMoi(null);
            form.setXacNhanMatKhau(null);
            return "auth/forgot-password-admin";
        }

        NguoiDung admin = account.orElseThrow();
        admin.setMatKhau(passwordEncoder.encode(form.getMatKhauMoi()));
        nguoiDungRepository.save(admin);

        redirectAttributes.addAttribute("reset", "true");
        return "redirect:/admin/dang-nhap";
    }

    private void normalize(ForgotPasswordForm form) {
        String email = StringUtils.trimWhitespace(form.getEmail());
        form.setEmail(email == null ? null : email.toLowerCase(Locale.ROOT));
        form.setMatKhauMoi(StringUtils.trimWhitespace(form.getMatKhauMoi()));
        form.setXacNhanMatKhau(StringUtils.trimWhitespace(form.getXacNhanMatKhau()));
    }

    private String validate(ForgotPasswordForm form, Optional<NguoiDung> account) {
        if (!StringUtils.hasText(form.getEmail())) {
            return "Email không được để trống.";
        }
        if (!EMAIL_PATTERN.matcher(form.getEmail()).matches()) {
            return "Email không đúng định dạng.";
        }
        if (!StringUtils.hasText(form.getMatKhauMoi())) {
            return "Mật khẩu mới không được để trống.";
        }
        if (form.getMatKhauMoi().length() < 6 || form.getMatKhauMoi().length() > 50) {
            return "Mật khẩu mới phải từ 6 đến 50 ký tự.";
        }
        if (!form.getMatKhauMoi().equals(form.getXacNhanMatKhau())) {
            return "Xác nhận mật khẩu mới không khớp.";
        }
        if (account.isEmpty() || !isAdmin(account.get())) {
            return "Không tìm thấy tài khoản Admin với email này.";
        }
        if (!account.get().isDangHoatDong()) {
            return "Tài khoản Admin đã bị khóa, không thể đặt lại mật khẩu.";
        }
        return null;
    }

    private boolean isAdmin(NguoiDung account) {
        return account.getVaiTro() != null
                && ADMIN_ROLE.equals(normalizeRole(account.getVaiTro().getTenVaiTro()));
    }

    private String normalizeRole(String roleName) {
        if (!StringUtils.hasText(roleName)) {
            return "";
        }
        return Normalizer.normalize(roleName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z0-9]", "")
                .toUpperCase(Locale.ROOT);
    }
}
