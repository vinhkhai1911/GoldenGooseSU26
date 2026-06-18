package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.repository.KichThuocRepository;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.repository.MauSacRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class ThuocTinhCrudTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private KichThuocRepository kichThuocRepository;

    @Autowired
    private MauSacRepository mauSacRepository;

    @Autowired
    private KieuDangRepository kieuDangRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        sanPhamChiTietRepository.deleteAll();
        kichThuocRepository.deleteAll();
        mauSacRepository.deleteAll();
        kieuDangRepository.deleteAll();
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void adminCanCreateUpdateAndDeleteSize() throws Exception {
        mockMvc.perform(post("/admin/kich-thuoc/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("ten", "44")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/kich-thuoc"));

        KichThuoc created = kichThuocRepository.findAll().get(0);
        assertThat(created.getTenKichThuoc()).isEqualTo("44");

        mockMvc.perform(post("/admin/kich-thuoc/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("ten", "45")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/kich-thuoc"));

        KichThuoc updated = kichThuocRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getTenKichThuoc()).isEqualTo("45");

        mockMvc.perform(post("/admin/kich-thuoc/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/kich-thuoc"));

        assertThat(kichThuocRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminCanCreateUpdateAndDeleteColor() throws Exception {
        mockMvc.perform(post("/admin/mau-sac/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("ten", "Xanh")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/mau-sac"));

        MauSac created = mauSacRepository.findAll().get(0);
        assertThat(created.getTenMau()).isEqualTo("Xanh");

        mockMvc.perform(post("/admin/mau-sac/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("ten", "Xanh Navy")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/mau-sac"));

        MauSac updated = mauSacRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getTenMau()).isEqualTo("Xanh Navy");

        mockMvc.perform(post("/admin/mau-sac/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/mau-sac"));

        assertThat(mauSacRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminCanCreateUpdateAndDeleteStyle() throws Exception {
        mockMvc.perform(post("/admin/kieu-dang/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("ten", "Cổ vừa")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/kieu-dang"));

        KieuDang created = kieuDangRepository.findAll().get(0);
        assertThat(created.getTenKieuDang()).isEqualTo("Cổ vừa");

        mockMvc.perform(post("/admin/kieu-dang/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("ten", "Cổ lửng")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/kieu-dang"));

        KieuDang updated = kieuDangRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getTenKieuDang()).isEqualTo("Cổ lửng");

        mockMvc.perform(post("/admin/kieu-dang/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/kieu-dang"));

        assertThat(kieuDangRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminCanOpenAttributePages() throws Exception {
        assertPagesOpen("/admin/kich-thuoc");
        assertPagesOpen("/admin/mau-sac");
        assertPagesOpen("/admin/kieu-dang");
    }

    private void assertPagesOpen(String basePath) throws Exception {
        mockMvc.perform(get(basePath)
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/thuoc-tinh/index"));

        mockMvc.perform(get(basePath + "/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/thuoc-tinh/form"));
    }
}
