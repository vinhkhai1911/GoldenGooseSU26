package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.ChatLieu;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.ChatLieuRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class SanPhamCrudTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private ChatLieuRepository chatLieuRepository;

    @Autowired
    private KieuDangRepository kieuDangRepository;

    @Autowired
    private HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        cleanData();
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        cleanData();
    }

    @Test
    void adminCanCreateUpdateAndDeleteProduct() throws Exception {
        DanhMuc danhMuc = createCategory("Nike");

        mockMvc.perform(post("/admin/san-pham/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idDanhMuc", danhMuc.getId().toString())
                        .param("tenSanPham", "Giày Test")
                        .param("giaGoc", "2900000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham"));

        SanPham created = sanPhamRepository.findAll().get(0);
        assertThat(created.getTenSanPham()).isEqualTo("Giày Test");
        assertThat(created.getGiaGoc()).isEqualByComparingTo(new BigDecimal("2900000"));
        assertThat(created.getDanhMuc().getId()).isEqualTo(danhMuc.getId());

        mockMvc.perform(get("/admin/san-pham")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/index"));

        mockMvc.perform(post("/admin/san-pham/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idDanhMuc", danhMuc.getId().toString())
                        .param("tenSanPham", "Giày Test Updated")
                        .param("giaGoc", "3100000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham"));

        SanPham updated = sanPhamRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getTenSanPham()).isEqualTo("Giày Test Updated");
        assertThat(updated.getGiaGoc()).isEqualByComparingTo(new BigDecimal("3100000"));

        mockMvc.perform(post("/admin/san-pham/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham"));

        assertThat(sanPhamRepository.findById(created.getId())).isEmpty();

        mockMvc.perform(post("/admin/san-pham/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("id", created.getId().toString())
                        .param("idDanhMuc", danhMuc.getId().toString())
                        .param("tenSanPham", "Giày Test New")
                        .param("giaGoc", "3200000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham"));

        assertThat(sanPhamRepository.findAll())
                .singleElement()
                .satisfies(newProduct -> {
                    assertThat(newProduct.getId()).isNotEqualTo(created.getId());
                    assertThat(newProduct.getTenSanPham()).isEqualTo("Giày Test New");
                });
    }

    @Test
    void adminCanOpenProductPages() throws Exception {
        mockMvc.perform(get("/admin/san-pham")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/index"));

        mockMvc.perform(get("/admin/san-pham/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/form"));
    }

    @Test
    void adminCanOpenProductListAndEditForm() throws Exception {
        DanhMuc danhMuc = createCategory("Nike");
        SanPham sanPham = createProduct(danhMuc, "Giày có chất liệu");
        sanPhamRepository.save(sanPham);

        mockMvc.perform(get("/admin/san-pham")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/index"));

        mockMvc.perform(get("/admin/san-pham/{id}/sua", sanPham.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/form"));
    }

    @Test
    void adminCanPaginateProductList() throws Exception {
        DanhMuc danhMuc = createCategory("Nike");
        for (int index = 1; index <= 11; index++) {
            createProduct(danhMuc, "Giày phân trang " + index);
        }

        org.springframework.test.web.servlet.MvcResult firstPageResult = mockMvc.perform(get("/admin/san-pham")
                        .param("page", "1")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/index"))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<SanPham> firstPage = (List<SanPham>) firstPageResult.getModelAndView().getModel().get("sanPhams");
        assertThat(firstPage).hasSize(10);
        assertThat(firstPageResult.getModelAndView().getModel().get("totalPages")).isEqualTo(2);

        org.springframework.test.web.servlet.MvcResult secondPageResult = mockMvc.perform(get("/admin/san-pham")
                        .param("page", "2")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andReturn();

        @SuppressWarnings("unchecked")
        List<SanPham> secondPage = (List<SanPham>) secondPageResult.getModelAndView().getModel().get("sanPhams");
        assertThat(secondPage).singleElement();
    }

    @Test
    void adminCannotCreateOrUpdateDuplicateProductName() throws Exception {
        DanhMuc danhMuc = createCategory("Nike");
        KieuDang kieuDang = createStyle("Cổ thấp");
        SanPham firstProduct = createProduct(danhMuc, "Giày Air Jordan 1 High");
        SanPham secondProduct = createProduct(danhMuc, "Giày Air Force 1 07");

        mockMvc.perform(post("/admin/san-pham/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idDanhMuc", danhMuc.getId().toString())
                        .param("idKieuDang", kieuDang.getId().toString())
                        .param("tenSanPham", "giày air jordan 1 high")
                        .param("giaGoc", "30000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham/them"))
                .andExpect(flash().attribute("error", "Tên sản phẩm đã tồn tại."));

        mockMvc.perform(post("/admin/san-pham/{id}/sua", secondProduct.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idDanhMuc", danhMuc.getId().toString())
                        .param("idKieuDang", kieuDang.getId().toString())
                        .param("tenSanPham", firstProduct.getTenSanPham())
                        .param("giaGoc", "4500000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham/" + secondProduct.getId() + "/sua"))
                .andExpect(flash().attribute("error", "Tên sản phẩm đã tồn tại."));

        assertThat(sanPhamRepository.findAll()).hasSize(2);
    }

    private DanhMuc createCategory(String name) {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setTenDanhMuc(name);
        danhMuc.setTrangThai(true);
        return danhMucRepository.save(danhMuc);
    }

    private SanPham createProduct(DanhMuc danhMuc, String name) {
        SanPham sanPham = new SanPham();
        sanPham.setDanhMuc(danhMuc);
        sanPham.setTenSanPham(name);
        sanPham.setGiaGoc(new BigDecimal("1000000"));
        sanPham.setTrangThai(true);
        return sanPhamRepository.save(sanPham);
    }

    private KieuDang createStyle(String name) {
        KieuDang kieuDang = new KieuDang();
        kieuDang.setTenKieuDang(name);
        kieuDang.setTrangThai(true);
        return kieuDangRepository.save(kieuDang);
    }

    private void cleanData() {
        sanPhamChiTietRepository.deleteAll();
        hinhAnhSanPhamRepository.deleteAll();
        sanPhamRepository.deleteAll();
        chatLieuRepository.deleteAll();
        danhMucRepository.deleteAll();
        kieuDangRepository.deleteAll();
    }
}
