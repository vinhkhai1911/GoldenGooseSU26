package com.example.datn_su26.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PortalLogoutHandler implements LogoutHandler {

    private final PortalSecurityContextRepository securityContextRepository;

    public PortalLogoutHandler(PortalSecurityContextRepository securityContextRepository) {
        this.securityContextRepository = securityContextRepository;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        String portal = resolvePortal(request, authentication);
        securityContextRepository.clearPortalContext(request, portal);
        SecurityContextHolder.clearContext();
    }

    private String resolvePortal(HttpServletRequest request, Authentication authentication) {
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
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
