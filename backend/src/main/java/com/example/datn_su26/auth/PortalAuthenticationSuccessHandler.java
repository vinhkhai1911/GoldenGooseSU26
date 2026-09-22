package com.example.datn_su26.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PortalAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final String MANAGEMENT_PORTAL = PortalSecurityContextRepository.MANAGEMENT_PORTAL;
    private static final String ADMIN_PORTAL = PortalSecurityContextRepository.ADMIN_PORTAL;
    private static final String STAFF_PORTAL = PortalSecurityContextRepository.STAFF_PORTAL;
    private static final String SHOPPING_PORTAL = PortalSecurityContextRepository.SHOPPING_PORTAL;

    private final PortalSecurityContextRepository securityContextRepository;

    public PortalAuthenticationSuccessHandler(PortalSecurityContextRepository securityContextRepository) {
        this.securityContextRepository = securityContextRepository;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));

        if (ADMIN_PORTAL.equals(portal)) {
            if (hasRole(authentication, "ROLE_ADMIN")) {
                redirect(request, response, "/admin");
                return;
            }
            rejectWrongPortal(request, response, "/admin/dang-nhap?roleError=true");
            return;
        }

        if (STAFF_PORTAL.equals(portal)) {
            if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
                redirect(request, response, "/nhan-vien");
                return;
            }
            rejectWrongPortal(request, response, "/nhan-vien/dang-nhap?roleError=true");
            return;
        }

        if (MANAGEMENT_PORTAL.equals(portal)) {
            if (hasRole(authentication, "ROLE_ADMIN")) {
                redirect(request, response, "/admin");
                return;
            }
            if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
                redirect(request, response, "/nhan-vien");
                return;
            }
            rejectWrongPortal(request, response, "/admin/dang-nhap?roleError=true");
            return;
        }

        if (SHOPPING_PORTAL.equals(portal)) {
            if (hasRole(authentication, "ROLE_KHACH_HANG")) {
                redirect(request, response, "/khach-hang");
                return;
            }
            rejectWrongPortal(
                    request,
                    response,
                    ShoppingClientContext.appendClientKey(request, "/mua-hang/dang-nhap?roleError=true"));
            return;
        }

        if (hasRole(authentication, "ROLE_ADMIN")) {
            redirect(request, response, "/admin");
            return;
        }
        if (hasRole(authentication, "ROLE_NHAN_VIEN")) {
            redirect(request, response, "/nhan-vien");
            return;
        }
        if (hasRole(authentication, "ROLE_KHACH_HANG")) {
            redirect(request, response, "/khach-hang");
            return;
        }
        rejectWrongPortal(request, response, "/access-denied");
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        // Keep the tab's clientKey on every portal redirect so a refresh of the
        // landing page reloads this tab's own account instead of the most recent login.
        response.sendRedirect(request.getContextPath() + ShoppingClientContext.appendClientKey(request, path));
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
    }

    private void rejectWrongPortal(
            HttpServletRequest request,
            HttpServletResponse response,
            String redirectPath) throws IOException {
        SecurityContextHolder.clearContext();
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
        securityContextRepository.clearPortalContext(request, portal);
        response.sendRedirect(request.getContextPath() + redirectPath);
    }
}
