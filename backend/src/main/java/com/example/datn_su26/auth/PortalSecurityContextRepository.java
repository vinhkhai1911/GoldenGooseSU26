package com.example.datn_su26.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpRequestResponseHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Stores a separate Spring Security context per browser tab.
 *
 * <p>Every tab carries a unique {@code clientKey} (minted on the login page and
 * threaded through URLs by {@code /js/login-client-key.js}). When a request
 * carries a clientKey, its authentication is stored under a dedicated session
 * attribute ({@code SPRING_SECURITY_CONTEXT_TAB_<clientKey>}), so several tabs of
 * the same browser (which all share one JSESSIONID) can stay logged in as
 * different accounts at the same time and survive a page refresh.</p>
 *
 * <p>When a request has no clientKey (e.g. the very first hit, or the MockMvc
 * tests) the legacy behaviour is used: management roles and shopping roles get
 * one session slot each, split by request path / role.</p>
 */
@Component
public class PortalSecurityContextRepository implements SecurityContextRepository {

    public static final String MANAGEMENT_PORTAL = "management";
    public static final String ADMIN_PORTAL = "admin";
    public static final String STAFF_PORTAL = "staff";
    public static final String SHOPPING_PORTAL = "shopping";
    public static final String MANAGEMENT_CONTEXT_KEY = "SPRING_SECURITY_CONTEXT_MANAGEMENT";
    public static final String ADMIN_CONTEXT_KEY = "SPRING_SECURITY_CONTEXT_ADMIN";
    public static final String STAFF_CONTEXT_KEY = "SPRING_SECURITY_CONTEXT_STAFF";
    public static final String SHOPPING_CONTEXT_KEY = "SPRING_SECURITY_CONTEXT_SHOPPING";
    private static final String TAB_CONTEXT_KEY_PREFIX = "SPRING_SECURITY_CONTEXT_TAB_";

    private final HttpSessionSecurityContextRepository managementRepository;
    private final HttpSessionSecurityContextRepository adminRepository;
    private final HttpSessionSecurityContextRepository staffRepository;
    private final HttpSessionSecurityContextRepository shoppingRepository;
    private final Map<String, HttpSessionSecurityContextRepository> tabRepositories = new ConcurrentHashMap<>();

    public PortalSecurityContextRepository() {
        this.managementRepository = createRepository(MANAGEMENT_CONTEXT_KEY);
        this.adminRepository = createRepository(ADMIN_CONTEXT_KEY);
        this.staffRepository = createRepository(STAFF_CONTEXT_KEY);
        this.shoppingRepository = createRepository(SHOPPING_CONTEXT_KEY);
    }

    @Override
    public SecurityContext loadContext(HttpRequestResponseHolder requestResponseHolder) {
        return resolveRepository(requestResponseHolder.getRequest()).loadContext(requestResponseHolder);
    }

    @Override
    public void saveContext(SecurityContext context, HttpServletRequest request, HttpServletResponse response) {
        HttpSessionSecurityContextRepository primaryRepository = resolveRepositoryForSave(context, request);
        primaryRepository.saveContext(context, request, response);

        HttpSessionSecurityContextRepository fallbackRepository = fallbackRepositoryForAuthenticatedPortal(context, request);
        if (fallbackRepository != null && fallbackRepository != primaryRepository) {
            fallbackRepository.saveContext(context, request, response);
        }
    }

    @Override
    public boolean containsContext(HttpServletRequest request) {
        return resolveRepository(request).containsContext(request);
    }

    public void clearPortalContext(HttpServletRequest request, String portal) {
        // Per-tab login: clear the slot belonging to the tab that logged out.
        // The portal fallback is cleared below too, so a newly opened tab does
        // not silently reuse an account that just logged out.
        String clientKey = ShoppingClientContext.resolveClientKey(request);
        if (StringUtils.hasText(clientKey)) {
            String contextKey = tabContextKey(clientKey);
            removeContext(request, contextKey);
        }

        // Legacy fallback (no clientKey): clear by portal.
        if (!StringUtils.hasText(portal) || MANAGEMENT_PORTAL.equals(portal) || ADMIN_PORTAL.equals(portal)) {
            removeContext(request, ADMIN_CONTEXT_KEY);
        }
        if (!StringUtils.hasText(portal) || MANAGEMENT_PORTAL.equals(portal) || STAFF_PORTAL.equals(portal)) {
            removeContext(request, STAFF_CONTEXT_KEY);
        }
        if (!StringUtils.hasText(portal) || MANAGEMENT_PORTAL.equals(portal)) {
            removeContext(request, MANAGEMENT_CONTEXT_KEY);
        }
        if (!StringUtils.hasText(portal) || SHOPPING_PORTAL.equals(portal)) {
            removeContext(request, SHOPPING_CONTEXT_KEY);
        }
    }

    private HttpSessionSecurityContextRepository resolveRepositoryForSave(
            SecurityContext context, HttpServletRequest request) {
        HttpSessionSecurityContextRepository tabRepository = tabRepository(request);
        if (tabRepository != null) {
            return tabRepository;
        }

        // No clientKey: route the unified-login context to the right legacy slot
        // based on the authenticated role.
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
        if (ADMIN_PORTAL.equals(portal)) {
            return adminRepository;
        }
        if (STAFF_PORTAL.equals(portal)) {
            return staffRepository;
        }
        if (!StringUtils.hasText(portal) && context != null && context.getAuthentication() != null) {
            if (hasAnyAuthority(context, "ROLE_ADMIN")) {
                return adminRepository;
            }
            if (hasAnyAuthority(context, "ROLE_NHAN_VIEN")) {
                return staffRepository;
            }
            if (hasAnyAuthority(context, "ROLE_KHACH_HANG")) {
                return shoppingRepository;
            }
        }
        return resolveRepository(request);
    }

    private HttpSessionSecurityContextRepository fallbackRepositoryForAuthenticatedPortal(
            SecurityContext context,
            HttpServletRequest request) {
        if (!isAuthenticated(context)) {
            return null;
        }
        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
        boolean adminAccount = hasAnyAuthority(context, "ROLE_ADMIN");
        boolean staffAccount = hasAnyAuthority(context, "ROLE_NHAN_VIEN");
        boolean managementAccount = adminAccount || staffAccount;
        boolean shoppingAccount = hasAnyAuthority(context, "ROLE_KHACH_HANG");

        if (ADMIN_PORTAL.equals(portal)) {
            return adminAccount ? adminRepository : null;
        }
        if (STAFF_PORTAL.equals(portal)) {
            return staffAccount ? staffRepository : null;
        }
        if (MANAGEMENT_PORTAL.equals(portal) && !managementAccount) {
            return null;
        }
        if (SHOPPING_PORTAL.equals(portal) && !shoppingAccount) {
            return null;
        }

        if (adminAccount) {
            return adminRepository;
        }
        if (staffAccount) {
            return staffRepository;
        }
        if (shoppingAccount) {
            return shoppingRepository;
        }
        return null;
    }

    private HttpSessionSecurityContextRepository resolveRepository(HttpServletRequest request) {
        HttpSessionSecurityContextRepository tabRepository = tabRepository(request);
        if (tabRepository != null && (isLoginRequest(request) || tabRepository.containsContext(request))) {
            return tabRepository;
        }

        String portal = StringUtils.trimWhitespace(request.getParameter("portal"));
        if (ADMIN_PORTAL.equals(portal)) {
            return adminRepository;
        }
        if (STAFF_PORTAL.equals(portal)) {
            return staffRepository;
        }
        if (MANAGEMENT_PORTAL.equals(portal)) {
            return managementRepository;
        }
        if (SHOPPING_PORTAL.equals(portal)) {
            return shoppingRepository;
        }

        String path = getRequestPath(request);
        if (path.startsWith("/admin/dang-nhap")) {
            return adminRepository;
        }
        if (path.startsWith("/nhan-vien/dang-nhap")) {
            return staffRepository;
        }
        if (path.startsWith("/admin")) {
            return resolveAdminPathRepository(request);
        }
        if (path.startsWith("/nhan-vien")) {
            return resolveStaffPathRepository(request);
        }
        if (path.startsWith("/quan-ly")) {
            return managementRepository;
        }
        if (path.startsWith("/khach-hang") || path.startsWith("/mua-hang")) {
            return shoppingRepository;
        }
        if (adminRepository.containsContext(request)) {
            return adminRepository;
        }
        if (staffRepository.containsContext(request)) {
            return staffRepository;
        }
        if (shoppingRepository.containsContext(request)) {
            return shoppingRepository;
        }
        return managementRepository;
    }

    private HttpSessionSecurityContextRepository resolveAdminPathRepository(HttpServletRequest request) {
        String path = getRequestPath(request);
        if (isSharedAdminOperationalPath(path) && !hasContext(request, ADMIN_CONTEXT_KEY)
                && hasContext(request, STAFF_CONTEXT_KEY)) {
            return staffRepository;
        }
        return adminRepository;
    }

    private HttpSessionSecurityContextRepository resolveStaffPathRepository(HttpServletRequest request) {
        String path = getRequestPath(request);
        if (isSharedStaffOperationalPath(path) && !hasContext(request, STAFF_CONTEXT_KEY)
                && hasContext(request, ADMIN_CONTEXT_KEY)) {
            return adminRepository;
        }
        return staffRepository;
    }

    private boolean isSharedAdminOperationalPath(String path) {
        return path.startsWith("/admin/danh-muc")
                || path.startsWith("/admin/kich-thuoc")
                || path.startsWith("/admin/mau-sac")
                || path.startsWith("/admin/chat-lieu")
                || path.startsWith("/admin/kieu-dang")
                || path.startsWith("/admin/san-pham")
                || path.startsWith("/admin/san-pham-chi-tiet")
                || path.startsWith("/admin/quan-ly-kho")
                || path.startsWith("/admin/khach-hang")
                || path.startsWith("/admin/gio-hang")
                || path.startsWith("/admin/hoa-don")
                || path.startsWith("/admin/nap-tien")
                || path.startsWith("/admin/tra-hang")
                || path.startsWith("/admin/ma-giam-gia")
                || path.startsWith("/admin/thong-ke");
    }

    private boolean isSharedStaffOperationalPath(String path) {
        return path.startsWith("/nhan-vien/ban-hang-tai-quay")
                || path.startsWith("/nhan-vien/tra-hang")
                || path.startsWith("/nhan-vien/thong-ke");
    }

    /**
     * Returns the per-tab repository for this request, or {@code null} when the
     * request carries no clientKey (legacy single-slot behaviour applies).
     */
    private HttpSessionSecurityContextRepository tabRepository(HttpServletRequest request) {
        String clientKey = ShoppingClientContext.resolveClientKey(request);
        if (!StringUtils.hasText(clientKey)) {
            return null;
        }
        return tabRepositories.computeIfAbsent(clientKey, key -> createRepository(tabContextKey(key)));
    }

    private boolean hasAnyAuthority(SecurityContext context, String... roles) {
        return context.getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> {
                    for (String role : roles) {
                        if (role.equals(authority)) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    private boolean isAuthenticated(SecurityContext context) {
        Authentication authentication = context == null ? null : context.getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private HttpSessionSecurityContextRepository createRepository(String contextKey) {
        HttpSessionSecurityContextRepository repository = new HttpSessionSecurityContextRepository();
        repository.setSpringSecurityContextKey(contextKey);
        repository.setDisableUrlRewriting(true);
        return repository;
    }

    private void removeContext(HttpServletRequest request, String contextKey) {
        if (request.getSession(false) != null) {
            request.getSession(false).removeAttribute(contextKey);
        }
    }

    private boolean hasContext(HttpServletRequest request, String contextKey) {
        return request.getSession(false) != null
                && request.getSession(false).getAttribute(contextKey) != null;
    }

    private boolean isLoginRequest(HttpServletRequest request) {
        return "POST".equalsIgnoreCase(request.getMethod()) && "/login".equals(getRequestPath(request));
    }

    private String tabContextKey(String clientKey) {
        return TAB_CONTEXT_KEY_PREFIX + clientKey;
    }

    private String getRequestPath(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (StringUtils.hasText(contextPath) && requestUri.startsWith(contextPath)) {
            return requestUri.substring(contextPath.length());
        }
        return requestUri;
    }
}
