package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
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
class KhachHangCrudTests {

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
        cleanCustomers();
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        cleanCustomers();
    }

    @Test
    void adminCanLockRestoreAndDeleteCustomer() throws Exception {
        VaiTro customerRole = findOrCreateCustomerRole();
        NguoiDung customer = createCustomer(customerRole, "Nguyen Van A", "customer-a@example.com");

        mockMvc.perform(post("/admin/khach-hang/{id}/khoa", customer.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/khach-hang"));
        assertThat(nguoiDungRepository.findById(customer.getId()).orElseThrow().getTrangThai()).isFalse();

        mockMvc.perform(post("/admin/khach-hang/{id}/mo-khoa", customer.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/khach-hang"))
                .andExpect(flash().attribute("success", "Khôi phục tài khoản khách hàng thành công."));
        assertThat(nguoiDungRepository.findById(customer.getId()).orElseThrow().getTrangThai()).isTrue();

        mockMvc.perform(post("/admin/khach-hang/{id}/xoa", customer.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/khach-hang"));

        assertThat(nguoiDungRepository.findById(customer.getId())).isEmpty();
    }

    @Test
    void adminCanOpenAndSearchCustomerList() throws Exception {
        VaiTro customerRole = findOrCreateCustomerRole();
        createCustomer(customerRole, "Nguyen Van A", "search-a@example.com");
        createCustomer(customerRole, "Tran Thi B", "search-b@example.com");

        mockMvc.perform(get("/admin/khach-hang")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/khach-hang/index"));

        mockMvc.perform(get("/admin/khach-hang")
                        .param("keyword", "Tran")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("keyword", "Tran"))
                .andExpect(model().attributeExists("khachHangs"));
    }

    @Test
    void adminCannotOpenCreateOrEditCustomerPages() throws Exception {
        VaiTro customerRole = findOrCreateCustomerRole();
        NguoiDung customer = createCustomer(customerRole, "Nguyen Van A", "no-edit@example.com");

        mockMvc.perform(get("/admin/khach-hang/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(post("/admin/khach-hang/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("hoTen", "New Customer")
                        .param("email", "new@example.com")
                        .param("matKhau", "123456")
                        .param("trangThai", "true"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(get("/admin/khach-hang/{id}/sua", customer.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(post("/admin/khach-hang/{id}/sua", customer.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("hoTen", "Changed")
                        .param("email", "changed@example.com"))
                .andExpect(status().is4xxClientError());

        NguoiDung unchanged = nguoiDungRepository.findById(customer.getId()).orElseThrow();
        assertThat(unchanged.getHoTen()).isEqualTo("Nguyen Van A");
        assertThat(unchanged.getEmail()).isEqualTo("no-edit@example.com");
        assertThat(nguoiDungRepository.findByVaiTroOrderByIdDesc(customerRole)).hasSize(1);
    }

    @Test
    void adminCannotLockNonCustomerAccount() throws Exception {
        VaiTro staffRole = findOrCreateRole("NHAN_VIEN", "NHÂN VIÊN");
        NguoiDung staff = createUser(staffRole, "Nhan Vien Test", "staff-test@example.com");

        mockMvc.perform(post("/admin/khach-hang/{id}/khoa", staff.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/khach-hang"))
                .andExpect(flash().attribute("error", "Không tìm thấy khách hàng."));

        assertThat(nguoiDungRepository.findById(staff.getId()).orElseThrow().getTrangThai()).isTrue();
        nguoiDungRepository.delete(staff);
    }

    private NguoiDung createCustomer(VaiTro customerRole, String hoTen, String email) {
        return createUser(customerRole, hoTen, email);
    }

    private NguoiDung createUser(VaiTro role, String hoTen, String email) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(role);
        nguoiDung.setHoTen(hoTen);
        nguoiDung.setEmail(email);
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(true);
        return nguoiDungRepository.save(nguoiDung);
    }

    private VaiTro findOrCreateCustomerRole() {
        return findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG");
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

    private void cleanCustomers() {
        vaiTroRepository.findAll().stream()
                .filter(vaiTro -> "KHACH_HANG".equals(normalizeRole(vaiTro.getTenVaiTro())))
                .findFirst()
                .ifPresent(vaiTro -> nguoiDungRepository.findByVaiTroOrderByIdDesc(vaiTro)
                        .forEach(nguoiDungRepository::delete));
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
        if ("NHANVIEN".equals(compactRole) || "STAFF".equals(compactRole)) {
            return "NHAN_VIEN";
        }
        return normalizedRole;
    }
}
