package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import java.text.Normalizer;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class CustomerAccountTests {

    private static final String REGISTER_EMAIL = "register-customer@example.com";
    private static final String FORGOT_EMAIL = "forgot-customer@example.com";
    private static final String DUPLICATE_EMAIL = "duplicate-customer@example.com";
    private static final String INITIAL_PASSWORD_EMAIL = "initial-password-customer@example.com";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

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
        deleteByEmail(REGISTER_EMAIL);
        deleteByEmail(FORGOT_EMAIL);
        deleteByEmail(DUPLICATE_EMAIL);
        deleteByEmail(INITIAL_PASSWORD_EMAIL);
    }

    @Test
    void publicShoppingAndAccountPagesAreAvailableWithoutLogin() throws Exception {
        mockMvc.perform(get("/mua-hang"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/san-pham"));

        mockMvc.perform(get("/mua-hang/san-pham"))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/public-shop"));

        mockMvc.perform(get("/mua-hang/dang-ky"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));

        mockMvc.perform(get("/mua-hang/quen-mat-khau"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"));

    }

    @Test
    void customerCanRegisterThenLogin() throws Exception {
        mockMvc.perform(post("/mua-hang/dang-ky")
                        .with(csrf())
                        .param("hoTen", "Nguyen Van Register")
                        .param("email", REGISTER_EMAIL)
                        .param("soDienThoai", "0912345678")
                        .param("matKhau", "123456")
                        .param("xacNhanMatKhau", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dang-nhap?registered=true"));

        NguoiDung savedCustomer = nguoiDungRepository.findByEmailIgnoreCase(REGISTER_EMAIL).orElseThrow();
        assertThat(savedCustomer.isDangHoatDong()).isTrue();
        assertThat(normalizeRole(savedCustomer.getVaiTro().getTenVaiTro())).isEqualTo("KHACH_HANG");
        assertThat(passwordEncoder.matches("123456", savedCustomer.getMatKhau())).isTrue();
        assertThat(savedCustomer.getSoDienThoai()).isEqualTo("0912345678");

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", REGISTER_EMAIL)
                        .param("password", "123456")
                        .param("portal", "shopping"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"))
                .andExpect(authenticated().withUsername(REGISTER_EMAIL));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "0912345678")
                        .param("password", "123456")
                        .param("portal", "shopping"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"))
                .andExpect(authenticated().withUsername(REGISTER_EMAIL));
    }

    @Test
    void registrationRejectsDuplicateEmail() throws Exception {
        createCustomer(DUPLICATE_EMAIL, "123456");

        mockMvc.perform(post("/mua-hang/dang-ky")
                        .with(csrf())
                        .param("hoTen", "Duplicate Customer")
                        .param("email", DUPLICATE_EMAIL)
                        .param("soDienThoai", "0912345679")
                        .param("matKhau", "123456")
                        .param("xacNhanMatKhau", "123456"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attribute("error", "Email này đã được đăng ký."));
    }

    @Test
    void customerCanResetPasswordThenLoginWithNewPassword() throws Exception {
        createCustomer(FORGOT_EMAIL, "oldpass");

        mockMvc.perform(post("/mua-hang/quen-mat-khau")
                        .with(csrf())
                        .param("email", FORGOT_EMAIL)
                        .param("matKhauMoi", "newpass123")
                        .param("xacNhanMatKhau", "newpass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dang-nhap?reset=true"));

        NguoiDung savedCustomer = nguoiDungRepository.findByEmailIgnoreCase(FORGOT_EMAIL).orElseThrow();
        assertThat(passwordEncoder.matches("newpass123", savedCustomer.getMatKhau())).isTrue();

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", FORGOT_EMAIL)
                        .param("password", "newpass123")
                        .param("portal", "shopping"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"))
                .andExpect(authenticated().withUsername(FORGOT_EMAIL));
    }

    @Test
    void adminCreatedCustomerSetsPasswordAfterEnteringEmailAtShoppingLogin() throws Exception {
        NguoiDung customer = createCustomer(INITIAL_PASSWORD_EMAIL, "temporary-password");
        customer.setYeuCauDatMatKhau(true);
        nguoiDungRepository.save(customer);

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", INITIAL_PASSWORD_EMAIL)
                        .param("password", "")
                        .param("portal", "shopping"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mua-hang/dat-mat-khau?email=" + INITIAL_PASSWORD_EMAIL));

        mockMvc.perform(get("/mua-hang/dat-mat-khau").param("email", INITIAL_PASSWORD_EMAIL))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/initial-password"))
                .andExpect(model().attributeExists("form"));

        mockMvc.perform(post("/mua-hang/dat-mat-khau")
                        .with(csrf())
                        .param("email", INITIAL_PASSWORD_EMAIL)
                        .param("matKhauMoi", "newpass123")
                        .param("xacNhanMatKhau", "newpass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"));

        NguoiDung activatedCustomer = nguoiDungRepository.findByEmailIgnoreCase(INITIAL_PASSWORD_EMAIL).orElseThrow();
        assertThat(activatedCustomer.isYeuCauDatMatKhau()).isFalse();
        assertThat(passwordEncoder.matches("newpass123", activatedCustomer.getMatKhau())).isTrue();
    }

    private NguoiDung createCustomer(String email, String password) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG"));
        nguoiDung.setHoTen("Customer Account Test");
        nguoiDung.setEmail(email);
        nguoiDung.setSoDienThoai("09" + Math.abs((long) email.hashCode()));
        nguoiDung.setMatKhau(passwordEncoder.encode(password));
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

    private void deleteByEmail(String email) {
        nguoiDungRepository.findByEmailIgnoreCase(email).ifPresent(nguoiDungRepository::delete);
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
