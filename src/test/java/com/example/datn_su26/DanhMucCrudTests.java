package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.service.DanhMucHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class DanhMucCrudTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private DanhMucHistoryService danhMucHistoryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        sanPhamChiTietRepository.deleteAll();
        hinhAnhSanPhamRepository.deleteAll();
        sanPhamRepository.deleteAll();
        danhMucRepository.deleteAll();
        danhMucHistoryService.deleteAll();
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void adminCanCreateUpdateAndDeleteCategory() throws Exception {
        mockMvc.perform(post("/admin/danh-muc/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("tenDanhMuc", "Vans")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/danh-muc"));

        DanhMuc created = danhMucRepository.findAll().get(0);
        assertThat(created.getTenDanhMuc()).isEqualTo("Vans");
        assertThat(created.getTrangThai()).isTrue();

        mockMvc.perform(post("/admin/danh-muc/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("tenDanhMuc", "Converse")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/danh-muc"));

        DanhMuc updated = danhMucRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getTenDanhMuc()).isEqualTo("Converse");
        assertThat(updated.getTrangThai()).isTrue();

        mockMvc.perform(post("/admin/danh-muc/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/danh-muc"));

        assertThat(danhMucRepository.findById(created.getId())).isEmpty();
        assertThat(danhMucHistoryService.findAll(null))
                .singleElement()
                .satisfies(history -> {
                    assertThat(history.idDanhMucCu()).isEqualTo(created.getId());
                    assertThat(history.tenDanhMuc()).isEqualTo("Converse");
                    assertThat(history.nguoiXoa()).isEqualTo("admin@beesport.com");
                });

        mockMvc.perform(post("/admin/danh-muc/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("id", created.getId().toString())
                        .param("tenDanhMuc", "New Balance")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/danh-muc"));

        assertThat(danhMucRepository.findAll())
                .singleElement()
                .satisfies(newCategory -> {
                    assertThat(newCategory.getId()).isNotEqualTo(created.getId());
                    assertThat(newCategory.getTenDanhMuc()).isEqualTo("New Balance");
                });
    }

    @Test
    void adminCanOpenCategoryPages() throws Exception {
        mockMvc.perform(get("/admin/danh-muc")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/danh-muc/index"));

        mockMvc.perform(get("/admin/danh-muc/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/danh-muc/form"));

        mockMvc.perform(get("/admin/danh-muc/lich-su")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/danh-muc/lich-su"));
    }
}
