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
import java.util.List;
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
class NhanVienCrudTests {

    private static final List<String> TEST_EMAILS = List.of(
            "staff-create@test.example",
            "staff-updated@test.example",
            "staff-search-a@test.example",
            "staff-search-b@test.example",
            "staff-duplicate@test.example",
            "customer-not-staff@test.example");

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
        cleanTestUsers();
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        cleanTestUsers();
    }

    @Test
    void adminCanCreateUpdateLockRestoreAndDeleteStaff() throws Exception {
        mockMvc.perform(post("/admin/nhan-vien/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("hoTen", "Nhan Vien Test")
                        .param("email", "staff-create@test.example")
                        .param("matKhau", "123456")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"));

        NguoiDung created = nguoiDungRepository.findByEmailIgnoreCase("staff-create@test.example").orElseThrow();
        assertThat(normalizeRole(created.getVaiTro().getTenVaiTro())).isEqualTo("NHAN_VIEN");
        assertThat(created.getHoTen()).isEqualTo("Nhan Vien Test");
        assertThat(passwordEncoder.matches("123456", created.getMatKhau())).isTrue();

        String oldPassword = created.getMatKhau();
        mockMvc.perform(post("/admin/nhan-vien/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("hoTen", "Nhan Vien Updated")
                        .param("email", "staff-updated@test.example")
                        .param("matKhau", "")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"));

        NguoiDung updated = nguoiDungRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getHoTen()).isEqualTo("Nhan Vien Updated");
        assertThat(updated.getEmail()).isEqualTo("staff-updated@test.example");
        assertThat(updated.getMatKhau()).isEqualTo(oldPassword);

        mockMvc.perform(post("/admin/nhan-vien/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("hoTen", "Nhan Vien Updated")
                        .param("email", "staff-updated@test.example")
                        .param("matKhau", "654321")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"));

        NguoiDung changedPassword = nguoiDungRepository.findById(created.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("654321", changedPassword.getMatKhau())).isTrue();

        mockMvc.perform(post("/admin/nhan-vien/{id}/khoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"));
        assertThat(nguoiDungRepository.findById(created.getId()).orElseThrow().getTrangThai()).isFalse();

        mockMvc.perform(post("/admin/nhan-vien/{id}/mo-khoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"));
        assertThat(nguoiDungRepository.findById(created.getId()).orElseThrow().getTrangThai()).isTrue();

        mockMvc.perform(post("/admin/nhan-vien/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"));

        assertThat(nguoiDungRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminCanOpenAndSearchStaffPages() throws Exception {
        VaiTro staffRole = findOrCreateRole("NHAN_VIEN", "NHÂN VIÊN");
        createUser(staffRole, "Nguyen Staff", "staff-search-a@test.example");
        createUser(staffRole, "Tran Staff", "staff-search-b@test.example");

        mockMvc.perform(get("/admin/nhan-vien")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/nhan-vien/index"));

        mockMvc.perform(get("/admin/nhan-vien/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/nhan-vien/form"));

        mockMvc.perform(get("/admin/nhan-vien")
                        .param("keyword", "Tran")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("keyword", "Tran"))
                .andExpect(model().attributeExists("nhanViens"));
    }

    @Test
    void adminCanPaginateStaffList() throws Exception {
        VaiTro staffRole = findOrCreateRole("NHAN_VIEN", "NHÂN VIÊN");
        int initialStaffCount = nguoiDungRepository.findByVaiTroOrderByIdDesc(staffRole).size();
        for (int index = 1; index <= 11; index++) {
            createUser(staffRole, "Nhân viên " + index, "staff-page-" + index + "@test.example");
        }

        int expectedTotalItems = initialStaffCount + 11;
        int expectedTotalPages = Math.max(1, (expectedTotalItems + 9) / 10);

        mockMvc.perform(get("/admin/nhan-vien")
                        .param("page", "2")
                        .with(user("admin@goldgoose.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 2))
                .andExpect(model().attribute("totalPages", expectedTotalPages))
                .andExpect(model().attribute("totalItems", expectedTotalItems))
                .andExpect(model().attributeExists("nhanViens"));
    }

    @Test
    void adminCannotCreateInvalidOrDuplicateStaff() throws Exception {
        VaiTro staffRole = findOrCreateRole("NHAN_VIEN", "NHÂN VIÊN");
        createUser(staffRole, "Duplicate Staff", "staff-duplicate@test.example");

        mockMvc.perform(post("/admin/nhan-vien/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("hoTen", "New Staff")
                        .param("email", "staff-duplicate@test.example")
                        .param("matKhau", "123456")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien/them"))
                .andExpect(flash().attribute("error", "Email này đã được sử dụng."));

        mockMvc.perform(post("/admin/nhan-vien/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("hoTen", "A")
                        .param("email", "staff-create@test.example")
                        .param("matKhau", "123")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien/them"))
                .andExpect(flash().attribute("error", "Họ tên nhân viên phải từ 2 đến 150 ký tự."));

        assertThat(nguoiDungRepository.findByEmailIgnoreCase("staff-create@test.example")).isEmpty();
    }

    @Test
    void adminCannotManageNonStaffAccount() throws Exception {
        VaiTro customerRole = findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG");
        NguoiDung customer = createUser(customerRole, "Customer Test", "customer-not-staff@test.example");

        mockMvc.perform(get("/admin/nhan-vien/{id}/sua", customer.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"))
                .andExpect(flash().attribute("error", "Không tìm thấy nhân viên."));

        mockMvc.perform(post("/admin/nhan-vien/{id}/khoa", customer.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/nhan-vien"))
                .andExpect(flash().attribute("error", "Không tìm thấy nhân viên."));

        assertThat(nguoiDungRepository.findById(customer.getId()).orElseThrow().getTrangThai()).isTrue();
    }

    private NguoiDung createUser(VaiTro role, String hoTen, String email) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(role);
        nguoiDung.setHoTen(hoTen);
        nguoiDung.setEmail(email);
        nguoiDung.setSoDienThoai(String.format(Locale.ROOT, "09%08d", Math.floorMod(email.hashCode(), 100_000_000)));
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

    private void cleanTestUsers() {
        TEST_EMAILS.forEach(email -> nguoiDungRepository.findByEmailIgnoreCase(email)
                .ifPresent(nguoiDungRepository::delete));
        nguoiDungRepository.findAll().stream()
                .filter(nguoiDung -> nguoiDung.getEmail() != null
                        && nguoiDung.getEmail().startsWith("staff-page-"))
                .forEach(nguoiDungRepository::delete);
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
