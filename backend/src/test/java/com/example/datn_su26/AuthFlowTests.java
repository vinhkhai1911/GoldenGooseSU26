package com.example.datn_su26;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import jakarta.servlet.http.HttpSession;
import java.text.Normalizer;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class AuthFlowTests {

    private static final String ADMIN_AUTH_EMAIL = "admin-auth@example.com";
    private static final String STAFF_AUTH_EMAIL = "staff-auth@example.com";
    private static final String BUYER_AUTH_EMAIL = "buyer-auth@example.com";
    private static final String SECOND_BUYER_AUTH_EMAIL = "buyer-auth-2@example.com";
    private static final String CATEGORY_AUTH_PREFIX = "AuthFlow ClientKey ";
    private static final String ADMIN_TAB = "admin-tab";
    private static final String STAFF_TAB = "staff-tab";
    private static final String SHOPPING_TAB_A = "shopping-tab-a";
    private static final String SHOPPING_TAB_B = "shopping-tab-b";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        nguoiDungRepository.findByEmailIgnoreCase(BUYER_AUTH_EMAIL)
                .ifPresent(nguoiDungRepository::delete);
        nguoiDungRepository.findByEmailIgnoreCase(SECOND_BUYER_AUTH_EMAIL)
                .ifPresent(nguoiDungRepository::delete);
        nguoiDungRepository.findByEmailIgnoreCase(ADMIN_AUTH_EMAIL)
                .ifPresent(nguoiDungRepository::delete);
        nguoiDungRepository.findByEmailIgnoreCase(STAFF_AUTH_EMAIL)
                .ifPresent(nguoiDungRepository::delete);
        danhMucRepository.findAll().stream()
                .filter(danhMuc -> danhMuc.getTenDanhMuc() != null
                        && danhMuc.getTenDanhMuc().startsWith(CATEGORY_AUTH_PREFIX))
                .forEach(danhMucRepository::delete);
    }

    @Test
    void portalSelectionAndProtectedPagesUseSeparateLoginScreens() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/portal"))
                .andExpect(content().string(containsString("/admin/dang-nhap")))
                .andExpect(content().string(containsString("/nhan-vien/dang-nhap")))
                .andExpect(content().string(containsString("/mua-hang/dang-nhap")));

        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dang-nhap"));

        mockMvc.perform(get("/nhan-vien"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/dang-nhap"));

        mockMvc.perform(get("/khach-hang"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap"));
    }

    @Test
    void loginRedirectPreservesClientKeyForProtectedPages() throws Exception {
        mockMvc.perform(get("/admin").param("clientKey", ADMIN_TAB))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dang-nhap?clientKey=" + ADMIN_TAB));

        mockMvc.perform(get("/nhan-vien").param("clientKey", STAFF_TAB))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/dang-nhap?clientKey=" + STAFF_TAB));

        mockMvc.perform(get("/khach-hang").param("clientKey", SHOPPING_TAB_A))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap?clientKey=" + SHOPPING_TAB_A));

        mockMvc.perform(get("/quan-ly").param("clientKey", ADMIN_TAB))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/portal"));
    }

    @Test
    void staffCanLoginFromManagementPortalAndOpenStaffDashboard() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .param("email", "nhanvien@beesport.com")
                        .param("password", "123456")
                        .param("portal", "staff")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien"))
                .andExpect(authenticated().withUsername("nhanvien@beesport.com"))
                .andReturn();

        HttpSession session = loginResult.getRequest().getSession(false);

        mockMvc.perform(get("/nhan-vien").session((org.springframework.mock.web.MockHttpSession) session))
                .andExpect(status().isOk());
    }

    @Test
    void staffCanOpenOperationalPagesFromStaffDashboard() throws Exception {
        mockMvc.perform(get("/nhan-vien")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("nhan-vien/dashboard"))
                .andExpect(content().string(containsString("/nhan-vien/thong-ke")));

        mockMvc.perform(get("/nhan-vien/thong-ke")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/thong-ke/index"))
                .andExpect(content().string(containsString("Thống kê theo tháng")))
                .andExpect(content().string(containsString("Phí sản phẩm")))
                .andExpect(content().string(containsString("Phí vận chuyển")));

        mockMvc.perform(get("/admin/thong-ke")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/thong-ke/index"));

        mockMvc.perform(get("/admin/san-pham")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/index"));

        mockMvc.perform(get("/admin/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/index"));

        mockMvc.perform(get("/admin/khach-hang")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/khach-hang/index"))
                .andExpect(content().string(not(containsString("/admin/nhan-vien"))));

        mockMvc.perform(get("/admin/nhan-vien")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dang-nhap?roleError=true"));
    }

    @Test
    void adminDashboardShowsOfflineSaleEntryPoint() throws Exception {
        createAdmin(ADMIN_AUTH_EMAIL);

        MvcResult loginResult = mockMvc.perform(post("/login")
                        .param("email", ADMIN_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "admin")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"))
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL))
                .andReturn();

        mockMvc.perform(get("/admin")
                        .session((MockHttpSession) loginResult.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(containsString("Bán hàng tại quầy")))
                .andExpect(content().string(containsString("/nhan-vien/ban-hang-tai-quay")))
                .andExpect(content().string(containsString("/admin/thong-ke")))
                .andExpect(content().string(not(containsString("Thống kê theo tháng"))));

        mockMvc.perform(get("/admin/thong-ke")
                        .session((MockHttpSession) loginResult.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/thong-ke/index"))
                .andExpect(content().string(containsString("Thống kê theo tháng")))
                .andExpect(content().string(containsString("Phí sản phẩm")))
                .andExpect(content().string(containsString("Phí vận chuyển")));
    }

    @Test
    void staffCannotLoginFromShoppingPortal() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "nhanvien@beesport.com")
                        .param("password", "123456")
                        .param("portal", "shopping")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap?roleError=true"));
    }

    @Test
    void customerCanLoginFromShoppingPortal() throws Exception {
        createCustomer(BUYER_AUTH_EMAIL);

        mockMvc.perform(post("/login")
                        .param("email", BUYER_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "shopping")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"))
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL));
    }

    @Test
    void customerCannotLoginFromManagementPortal() throws Exception {
        createCustomer(BUYER_AUTH_EMAIL);

        mockMvc.perform(post("/login")
                        .param("email", BUYER_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "admin")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dang-nhap?roleError=true"));
    }

    @Test
    void refreshingWrongPortalRedirectsToRequestedPortalLogin() throws Exception {
        mockMvc.perform(get("/khach-hang/gio-hang")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap?roleError=true"));

        mockMvc.perform(get("/admin")
                        .with(user("buyer-auth@example.com").roles("KHACH_HANG")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dang-nhap?roleError=true"));

        mockMvc.perform(get("/admin")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dang-nhap?roleError=true"));
    }

    @Test
    void accessDeniedPageRedirectsAuthenticatedUsersToCurrentRoleDashboard() throws Exception {
        mockMvc.perform(get("/access-denied")
                        .param("clientKey", ADMIN_TAB)
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?clientKey=" + ADMIN_TAB));

        mockMvc.perform(get("/access-denied")
                        .param("clientKey", STAFF_TAB)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien?clientKey=" + STAFF_TAB));

        mockMvc.perform(get("/access-denied")
                        .param("clientKey", SHOPPING_TAB_A)
                        .with(user("buyer-auth@example.com").roles("KHACH_HANG")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang?clientKey=" + SHOPPING_TAB_A));

        mockMvc.perform(get("/access-denied").param("clientKey", SHOPPING_TAB_A))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/access-denied"))
                .andExpect(content().string(containsString("gg-access-denied-auto-redirect")))
                .andExpect(content().string(containsString("/dashboard")));
    }

    @Test
    void managementAndCustomerCanStayLoggedInInSameBrowserSession() throws Exception {
        createAdmin(ADMIN_AUTH_EMAIL);
        createCustomer(BUYER_AUTH_EMAIL);

        MvcResult managementLogin = mockMvc.perform(post("/login")
                        .param("email", ADMIN_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "admin")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"))
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL))
                .andReturn();

        MockHttpSession sharedSession = (MockHttpSession) managementLogin.getRequest().getSession(false);

        MvcResult shoppingLogin = mockMvc.perform(post("/login")
                        .session(sharedSession)
                        .param("email", BUYER_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "shopping")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"))
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL))
                .andReturn();

        sharedSession = (MockHttpSession) shoppingLogin.getRequest().getSession(false);

        mockMvc.perform(get("/admin").session(sharedSession))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL));

        mockMvc.perform(get("/khach-hang").session(sharedSession))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL));

        mockMvc.perform(post("/logout")
                        .session(sharedSession)
                        .param("portal", "shopping")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap?logout=true"));

        mockMvc.perform(get("/admin").session(sharedSession))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL));

        mockMvc.perform(get("/khach-hang").session(sharedSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap"));
    }

    @Test
    void staleClientKeyFallsBackToLegacyPortalSessionOnReload() throws Exception {
        createAdmin(ADMIN_AUTH_EMAIL);

        MvcResult managementLogin = mockMvc.perform(post("/login")
                        .param("email", ADMIN_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "admin")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"))
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL))
                .andReturn();

        MockHttpSession sharedSession = (MockHttpSession) managementLogin.getRequest().getSession(false);

        mockMvc.perform(get("/admin")
                        .session(sharedSession)
                        .param("clientKey", "stale-tab-key"))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL));
    }

    @Test
    void tabLoginDoesNotLeakIntoFreshTabsWithoutClientKey() throws Exception {
        createAdmin(ADMIN_AUTH_EMAIL);
        createCustomer(BUYER_AUTH_EMAIL);

        MvcResult adminLogin = mockMvc.perform(post("/login")
                        .param("email", ADMIN_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "admin")
                        .param("clientKey", ADMIN_TAB)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?clientKey=" + ADMIN_TAB))
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL))
                .andReturn();

        MockHttpSession sharedSession = (MockHttpSession) adminLogin.getRequest().getSession(false);

        mockMvc.perform(get("/admin").session(sharedSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dang-nhap"));

        MvcResult customerLogin = mockMvc.perform(post("/login")
                        .session(sharedSession)
                        .param("email", BUYER_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("clientKey", SHOPPING_TAB_A)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang?clientKey=" + SHOPPING_TAB_A))
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL))
                .andReturn();

        sharedSession = (MockHttpSession) customerLogin.getRequest().getSession(false);

        mockMvc.perform(get("/khach-hang").session(sharedSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap"));

        mockMvc.perform(get("/admin")
                        .session(sharedSession)
                        .param("clientKey", ADMIN_TAB))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL));
    }

    @Test
    void twoCustomersCanStayLoggedInInDifferentTabsOfSameBrowserSession() throws Exception {
        createCustomer(BUYER_AUTH_EMAIL);
        createCustomer(SECOND_BUYER_AUTH_EMAIL);

        MvcResult firstCustomerLogin = mockMvc.perform(post("/login")
                        .param("email", BUYER_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "shopping")
                        .param("clientKey", SHOPPING_TAB_A)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang?clientKey=" + SHOPPING_TAB_A))
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL))
                .andReturn();

        MockHttpSession sharedSession = (MockHttpSession) firstCustomerLogin.getRequest().getSession(false);

        MvcResult secondCustomerLogin = mockMvc.perform(post("/login")
                        .session(sharedSession)
                        .param("email", SECOND_BUYER_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "shopping")
                        .param("clientKey", SHOPPING_TAB_B)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang?clientKey=" + SHOPPING_TAB_B))
                .andExpect(authenticated().withUsername(SECOND_BUYER_AUTH_EMAIL))
                .andReturn();

        sharedSession = (MockHttpSession) secondCustomerLogin.getRequest().getSession(false);

        mockMvc.perform(get("/khach-hang")
                        .session(sharedSession)
                        .param("clientKey", SHOPPING_TAB_A))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL));

        mockMvc.perform(get("/khach-hang")
                        .session(sharedSession)
                        .param("clientKey", SHOPPING_TAB_B))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(SECOND_BUYER_AUTH_EMAIL));

        mockMvc.perform(post("/logout")
                        .session(sharedSession)
                        .param("portal", "shopping")
                        .param("clientKey", SHOPPING_TAB_A)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dang-nhap?logout=true&clientKey=" + SHOPPING_TAB_A));

        mockMvc.perform(get("/khach-hang")
                        .session(sharedSession)
                        .param("clientKey", SHOPPING_TAB_B))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(SECOND_BUYER_AUTH_EMAIL));
    }

    @Test
    void adminStaffAndCustomerTabsSurviveReloadsInSameBrowserSession() throws Exception {
        createAdmin(ADMIN_AUTH_EMAIL);
        createStaff(STAFF_AUTH_EMAIL);
        createCustomer(BUYER_AUTH_EMAIL);

        MvcResult adminLogin = mockMvc.perform(post("/login")
                        .param("email", ADMIN_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "admin")
                        .param("clientKey", ADMIN_TAB)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?clientKey=" + ADMIN_TAB))
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL))
                .andReturn();

        MockHttpSession sharedSession = (MockHttpSession) adminLogin.getRequest().getSession(false);

        MvcResult staffLogin = mockMvc.perform(post("/login")
                        .session(sharedSession)
                        .param("email", STAFF_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "staff")
                        .param("clientKey", STAFF_TAB)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien?clientKey=" + STAFF_TAB))
                .andExpect(authenticated().withUsername(STAFF_AUTH_EMAIL))
                .andReturn();

        sharedSession = (MockHttpSession) staffLogin.getRequest().getSession(false);

        MvcResult customerLogin = mockMvc.perform(post("/login")
                        .session(sharedSession)
                        .param("email", BUYER_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("clientKey", SHOPPING_TAB_A)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang?clientKey=" + SHOPPING_TAB_A))
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL))
                .andReturn();

        sharedSession = (MockHttpSession) customerLogin.getRequest().getSession(false);

        mockMvc.perform(get("/admin")
                        .session(sharedSession)
                        .param("clientKey", ADMIN_TAB))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL));

        mockMvc.perform(get("/nhan-vien")
                        .session(sharedSession)
                        .param("clientKey", STAFF_TAB))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(STAFF_AUTH_EMAIL));

        mockMvc.perform(get("/khach-hang")
                        .session(sharedSession)
                        .param("clientKey", SHOPPING_TAB_A))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(BUYER_AUTH_EMAIL));
    }

    @Test
    void controllerActionRedirectPreservesClientKeyAndTabAuthentication() throws Exception {
        createAdmin(ADMIN_AUTH_EMAIL);

        MvcResult adminLogin = mockMvc.perform(post("/login")
                        .param("email", ADMIN_AUTH_EMAIL)
                        .param("password", "123456")
                        .param("portal", "admin")
                        .param("clientKey", ADMIN_TAB)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?clientKey=" + ADMIN_TAB))
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL))
                .andReturn();

        MockHttpSession sharedSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
        String categoryName = CATEGORY_AUTH_PREFIX + System.nanoTime();

        MvcResult actionResult = mockMvc.perform(post("/admin/danh-muc/them")
                        .session(sharedSession)
                        .param("clientKey", ADMIN_TAB)
                        .param("tenDanhMuc", categoryName)
                        .param("trangThai", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/danh-muc?clientKey=" + ADMIN_TAB))
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL))
                .andReturn();

        sharedSession = (MockHttpSession) actionResult.getRequest().getSession(false);

        mockMvc.perform(get("/admin/danh-muc")
                        .session(sharedSession)
                        .param("clientKey", ADMIN_TAB))
                .andExpect(status().isOk())
                .andExpect(authenticated().withUsername(ADMIN_AUTH_EMAIL));
    }

    private NguoiDung createAdmin(String email) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("ADMIN", "ADMIN"));
        nguoiDung.setHoTen("Admin Auth");
        nguoiDung.setEmail(email);
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(true);
        return nguoiDungRepository.save(nguoiDung);
    }

    private NguoiDung createStaff(String email) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("NHAN_VIEN", "NHÂN VIÊN"));
        nguoiDung.setHoTen("Staff Auth");
        nguoiDung.setEmail(email);
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(true);
        return nguoiDungRepository.save(nguoiDung);
    }

    private NguoiDung createCustomer(String email) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG"));
        nguoiDung.setHoTen("Khach Hang Auth");
        nguoiDung.setEmail(email);
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(true);
        return nguoiDungRepository.save(nguoiDung);
    }

    private VaiTro findOrCreateRole(String roleCode, String roleName) {
        return vaiTroRepository.findAll().stream()
                .filter(vaiTro -> roleCode.equals(normalizeRole(vaiTro.getTenVaiTro())))
                .findFirst()
                .orElseGet(() -> {
                    VaiTro vaiTro = new VaiTro();
                    vaiTro.setTenVaiTro(roleName);
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                });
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
            return "KHACH_HANG";
        }
        return normalizedRole;
    }
}
