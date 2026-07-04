package com.example.datn_su26.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PortalAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
        String loginPath = switch (portal == null ? "" : portal) {
            case PortalSecurityContextRepository.ADMIN_PORTAL -> "/admin/dang-nhap?error=true";
            case PortalSecurityContextRepository.STAFF_PORTAL -> "/nhan-vien/dang-nhap?error=true";
            case PortalSecurityContextRepository.SHOPPING_PORTAL -> "/mua-hang/dang-nhap?error=true";
            case PortalSecurityContextRepository.MANAGEMENT_PORTAL -> "/admin/dang-nhap?error=true";
            default -> "/dang-nhap?error=true";
        };
        String redirectPath = ShoppingClientContext.appendClientKey(request, loginPath);
        response.sendRedirect(request.getContextPath() + redirectPath);
    }
}
