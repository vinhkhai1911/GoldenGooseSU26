package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class AuthController {

    @ModelAttribute("clientKey")
    public String clientKey(HttpServletRequest request) {
        return ShoppingClientContext.resolveClientKey(request);
    }

    @GetMapping("/")
    public String home(Authentication authentication, HttpServletRequest request) {
        return resolveHome(authentication, request, "auth/portal");
    }

    @GetMapping("/dang-nhap")
    public String unifiedLogin(Authentication authentication, HttpServletRequest request) {
        return resolveHome(authentication, request, "auth/portal");
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request) {
        return redirectWithClientKey(request, "/dang-nhap");
    }

    @GetMapping("/quan-ly")
    public String managementPortal(Authentication authentication, HttpServletRequest request) {
        return resolveHome(authentication, request, "auth/portal");
    }

    @GetMapping({"/admin/dang-nhap", "/quan-ly/dang-nhap"})
    public String adminLogin() {
        return "auth/login-admin";
    }

    @GetMapping("/nhan-vien/dang-nhap")
    public String staffLogin() {
        return "auth/login-nhan-vien";
    }

    @GetMapping("/mua-hang/dang-nhap")
    public String shoppingLogin() {
        return "auth/login-mua-hang";
    }

    @GetMapping("/mua-hang")
    public String shoppingPortal(Authentication authentication, HttpServletRequest request) {
        return redirectToShopping(request, "/mua-hang/san-pham");
    }

    /**
     * Auto-detect the signed-in account and route to the matching home, or fall
     * back to {@code fallback} (the unified login page) for anonymous visitors.
     */
    private String resolveHome(Authentication authentication, HttpServletRequest request, String fallback) {
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return redirectWithClientKey(request, "/admin");
        }
        if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
            return redirectWithClientKey(request, "/nhan-vien");
        }
        if (hasRole(authentication, "ROLE_KHACH_HANG")) {
            return redirectWithClientKey(request, "/khach-hang");
        }
        if (isAuthenticated(authentication)) {
            return "redirect:/access-denied";
        }
        return fallback;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, HttpServletRequest request) {
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return redirectWithClientKey(request, "/admin");
        }
        if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
            return redirectWithClientKey(request, "/nhan-vien");
        }
        if (hasRole(authentication, "ROLE_KHACH_HANG")) {
            return redirectWithClientKey(request, "/khach-hang");
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Authentication authentication, HttpServletRequest request) {
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return redirectWithClientKey(request, "/admin");
        }
        if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
            return redirectWithClientKey(request, "/nhan-vien");
        }
        if (hasRole(authentication, "ROLE_KHACH_HANG")) {
            return redirectWithClientKey(request, "/khach-hang");
        }
        return "auth/access-denied";
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean hasRole(Authentication authentication, String role) {
        return isAuthenticated(authentication)
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
    }

    private String redirectToShopping(HttpServletRequest request, String path) {
        return redirectWithClientKey(request, path);
    }

    private String redirectWithClientKey(HttpServletRequest request, String path) {
        return "redirect:" + ShoppingClientContext.appendClientKey(request, path);
    }
}
