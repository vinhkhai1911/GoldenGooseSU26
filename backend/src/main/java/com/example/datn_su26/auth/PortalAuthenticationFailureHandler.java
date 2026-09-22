package com.example.datn_su26.auth;

import com.example.datn_su26.repository.NguoiDungRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PortalAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final NguoiDungRepository nguoiDungRepository;

    public PortalAuthenticationFailureHandler(NguoiDungRepository nguoiDungRepository) {
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
        if (PortalSecurityContextRepository.SHOPPING_PORTAL.equals(portal)) {
            String email = StringUtils.trimWhitespace(request.getParameter("email"));
            boolean requiresInitialPassword = StringUtils.hasText(email)
                    && nguoiDungRepository.findByEmailIgnoreCase(email)
                    .map(nguoiDung -> nguoiDung.isDangHoatDong() && nguoiDung.isYeuCauDatMatKhau())
                    .orElse(false);
            if (requiresInitialPassword) {
                String setupPath = "/mua-hang/dat-mat-khau?email="
                        + URLEncoder.encode(email, StandardCharsets.UTF_8);
                response.sendRedirect(request.getContextPath()
                        + ShoppingClientContext.appendClientKey(request, setupPath));
                return;
            }
        }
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
