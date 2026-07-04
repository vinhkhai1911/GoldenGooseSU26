package com.example.datn_su26.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PortalLogoutSuccessHandler implements LogoutSuccessHandler {

    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
        String resolvedPortal = resolvePortal(portal, authentication);
        String redirectPath = switch (resolvedPortal == null ? "" : resolvedPortal) {
            case PortalSecurityContextRepository.ADMIN_PORTAL ->
                    ShoppingClientContext.appendClientKey(request, "/admin/dang-nhap?logout=true");
            case PortalSecurityContextRepository.STAFF_PORTAL ->
                    ShoppingClientContext.appendClientKey(request, "/nhan-vien/dang-nhap?logout=true");
            case PortalSecurityContextRepository.SHOPPING_PORTAL ->
                    ShoppingClientContext.appendClientKey(request, "/mua-hang/dang-nhap?logout=true");
            default -> ShoppingClientContext.appendClientKey(request, "/?logout=true");
        };
        response.sendRedirect(request.getContextPath() + redirectPath);
    }

    private String resolvePortal(String portal, Authentication authentication) {
        if (PortalSecurityContextRepository.MANAGEMENT_PORTAL.equals(portal)) {
            if (hasRole(authentication, "ROLE_ADMIN")) {
                return PortalSecurityContextRepository.ADMIN_PORTAL;
            }
            if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
                return PortalSecurityContextRepository.STAFF_PORTAL;
            }
        }
        return portal;
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
    }
}
