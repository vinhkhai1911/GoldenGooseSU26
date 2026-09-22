package com.example.datn_su26.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public class RoleAwareAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException, ServletException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String redirectPath = resolveRedirectPath(request, authentication);
        // Preserve the tab's clientKey so the user lands back in their own tab session.
        response.sendRedirect(request.getContextPath()
                + ShoppingClientContext.appendClientKey(request, redirectPath));
    }

    private String resolveRedirectPath(HttpServletRequest request, Authentication authentication) {
        String path = getRequestPath(request);
        if (path.startsWith("/admin")) {
            if (hasRole(authentication, "ROLE_ADMIN")) {
                return "/admin";
            }
            if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
                return "/nhan-vien";
            }
            return "/admin/dang-nhap?roleError=true";
        }
        if (path.startsWith("/nhan-vien")) {
            return hasRole(authentication, "ROLE_NHAN_VIEN") ? "/nhan-vien" : "/nhan-vien/dang-nhap?roleError=true";
        }
        if (path.startsWith("/khach-hang")) {
            return hasRole(authentication, "ROLE_KHACH_HANG") ? "/khach-hang" : "/mua-hang/dang-nhap?roleError=true";
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return "/admin";
        }
        if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
            return "/nhan-vien";
        }
        if (hasRole(authentication, "ROLE_KHACH_HANG")) {
            return "/khach-hang";
        }
        return "/access-denied";
    }

    private String getRequestPath(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isBlank() && requestUri.startsWith(contextPath)) {
            return requestUri.substring(contextPath.length());
        }
        return requestUri;
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
    }
}
