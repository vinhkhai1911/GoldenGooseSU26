package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.HinhAnhSanPham;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class SanPhamImageTests {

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
    void adminCanUploadAndViewProductImages() throws Exception {
        SanPham sanPham = createProduct();
        MockMultipartFile imageFile = new MockMultipartFile(
                "files",
                "sneaker.png",
                "image/png",
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10});

        mockMvc.perform(multipart("/admin/san-pham/{id}/anh", sanPham.getId())
                        .file(imageFile)
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham/" + sanPham.getId() + "/anh"));

        assertThat(hinhAnhSanPhamRepository.findBySanPhamOrderByIdDesc(sanPham))
                .singleElement()
                .satisfies(image -> {
                    assertThat(image.getUrl()).startsWith("/uploads/san-pham/");
                    assertThat(image.getUrl()).endsWith(".png");
                    assertThat(image.getTrangThai()).isTrue();
                });

        mockMvc.perform(get("/admin/san-pham/{id}/anh", sanPham.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham/anh"));
    }

    @Test
    void adminCannotUploadNonImageFile() throws Exception {
        SanPham sanPham = createProduct();
        MockMultipartFile textFile = new MockMultipartFile(
                "files",
                "note.txt",
                "text/plain",
                "not image".getBytes());

        mockMvc.perform(multipart("/admin/san-pham/{id}/anh", sanPham.getId())
                        .file(textFile)
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham/" + sanPham.getId() + "/anh"));

        assertThat(hinhAnhSanPhamRepository.findBySanPhamOrderByIdDesc(sanPham)).isEmpty();
    }

    @Test
    void adminCanUpdateProductImage() throws Exception {
        SanPham sanPham = createProduct();
        HinhAnhSanPham image = createImage(sanPham, "/uploads/san-pham/old.png", true);
        MockMultipartFile newImageFile = new MockMultipartFile(
                "file",
                "new-sneaker.webp",
                "image/webp",
                new byte[]{'R', 'I', 'F', 'F'});

        mockMvc.perform(multipart("/admin/san-pham/{id}/anh/{idAnh}/sua", sanPham.getId(), image.getId())
                        .file(newImageFile)
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham/" + sanPham.getId() + "/anh"));

        HinhAnhSanPham updatedImage = hinhAnhSanPhamRepository.findById(image.getId()).orElseThrow();
        assertThat(updatedImage.getUrl()).startsWith("/uploads/san-pham/");
        assertThat(updatedImage.getUrl()).endsWith(".webp");
        assertThat(updatedImage.getTrangThai()).isFalse();
    }

    @Test
    void adminCanDeleteProductImage() throws Exception {
        SanPham sanPham = createProduct();
        HinhAnhSanPham image = createImage(sanPham, "/uploads/san-pham/delete-me.png", true);

        mockMvc.perform(post("/admin/san-pham/{id}/anh/{idAnh}/xoa", sanPham.getId(), image.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham/" + sanPham.getId() + "/anh"));

        assertThat(hinhAnhSanPhamRepository.findById(image.getId())).isEmpty();
    }

    private SanPham createProduct() {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setTenDanhMuc("Nike");
        danhMuc.setTrangThai(true);
        DanhMuc savedDanhMuc = danhMucRepository.save(danhMuc);

        SanPham sanPham = new SanPham();
        sanPham.setDanhMuc(savedDanhMuc);
        sanPham.setTenSanPham("Giay Test");
        sanPham.setGiaGoc(new BigDecimal("2900000"));
        sanPham.setTrangThai(true);
        return sanPhamRepository.save(sanPham);
    }

    private HinhAnhSanPham createImage(SanPham sanPham, String url, boolean trangThai) {
        HinhAnhSanPham image = new HinhAnhSanPham();
        image.setSanPham(sanPham);
        image.setUrl(url);
        image.setTrangThai(trangThai);
        return hinhAnhSanPhamRepository.save(image);
    }

    private void cleanData() {
        sanPhamChiTietRepository.deleteAll();
        hinhAnhSanPhamRepository.deleteAll();
        sanPhamRepository.deleteAll();
        danhMucRepository.deleteAll();
    }
}
