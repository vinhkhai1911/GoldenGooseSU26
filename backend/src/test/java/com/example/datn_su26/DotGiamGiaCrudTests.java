package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.DotGiamGia;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.DotGiamGiaRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
class DotGiamGiaCrudTests {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Autowired private WebApplicationContext context;
    @Autowired private DotGiamGiaRepository dotGiamGiaRepository;
    @Autowired private SanPhamRepository sanPhamRepository;
    @Autowired private SanPhamChiTietRepository sanPhamChiTietRepository;
    private MockMvc mockMvc;
    private SanPham sanPham;
    private SanPhamChiTiet sanPhamChiTiet;

    @BeforeEach
    void setUp() {
        dotGiamGiaRepository.deleteAll();
        sanPhamRepository.deleteAll();
        sanPham = new SanPham();
        sanPham.setTenSanPham("Sản phẩm áp dụng đợt giảm");
        sanPham.setGiaGoc(new BigDecimal("3000000"));
        sanPham.setTrangThai(true);
        sanPham = sanPhamRepository.save(sanPham);
        sanPhamChiTiet = new SanPhamChiTiet();
        sanPhamChiTiet.setSanPham(sanPham);
        sanPhamChiTiet.setSoLuong(10);
        sanPhamChiTiet.setGiaBan(new BigDecimal("3000000"));
        sanPhamChiTiet.setTrangThai(true);
        sanPhamChiTiet = sanPhamChiTietRepository.save(sanPhamChiTiet);
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        dotGiamGiaRepository.deleteAll();
        sanPhamChiTietRepository.deleteAll();
        sanPhamRepository.deleteAll();
    }

    @Test
    void adminCanOpenAndCreateDiscountCampaign() throws Exception {
        mockMvc.perform(get("/admin/dot-giam-gia").with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dot-giam-gia/index"));
        mockMvc.perform(get("/admin/dot-giam-gia/them").with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dot-giam-gia/form"));

        String from = LocalDateTime.now().minusMinutes(1).format(DATE_FORMATTER);
        String to = LocalDateTime.now().plusDays(5).format(DATE_FORMATTER);
        mockMvc.perform(post("/admin/dot-giam-gia/them")
                        .with(user("admin@test.com").roles("ADMIN")).with(csrf())
                        .param("maDot", "dgg-he2026")
                        .param("tenDot", "Giảm giá mùa hè")
                        .param("kieuGiamGia", "PERCENT")
                        .param("giaTriGiam", "10")
                        .param("ngayBatDau", from)
                        .param("ngayKetThuc", to)
                        .param("trangThai", "true")
                        .param("idSanPhams", sanPham.getId().toString())
                        .param("idSanPhamChiTiets", sanPhamChiTiet.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dot-giam-gia"));

        DotGiamGia campaign = dotGiamGiaRepository.findAll().get(0);
        assertThat(campaign.getMaDot()).isEqualTo("DGG-HE2026");
        assertThat(campaign.getSanPhams()).extracting(SanPham::getId).containsExactly(sanPham.getId());
        assertThat(campaign.getSanPhamChiTiets()).extracting(SanPhamChiTiet::getId).containsExactly(sanPhamChiTiet.getId());
    }

    @Test
    void adminCanUpdateAndDeleteDiscountCampaign() throws Exception {
        DotGiamGia campaign = new DotGiamGia();
        campaign.setMaDot("DGG-CU");
        campaign.setTenDot("Đợt giảm giá cũ");
        campaign.setKieuGiamGia("PERCENT");
        campaign.setGiaTriGiam(new BigDecimal("10"));
        campaign.setNgayBatDau(LocalDateTime.now().minusDays(1));
        campaign.setNgayKetThuc(LocalDateTime.now().plusDays(2));
        campaign.setTrangThai(true);
        campaign.getSanPhams().add(sanPham);
        campaign.getSanPhamChiTiets().add(sanPhamChiTiet);
        campaign = dotGiamGiaRepository.save(campaign);

        String from = LocalDateTime.now().minusMinutes(1).format(DATE_FORMATTER);
        String to = LocalDateTime.now().plusDays(7).format(DATE_FORMATTER);
        mockMvc.perform(get("/admin/dot-giam-gia/{id}/sua", campaign.getId())
                        .with(user("admin@test.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dot-giam-gia/form"));
        mockMvc.perform(post("/admin/dot-giam-gia/{id}/sua", campaign.getId())
                        .with(user("admin@test.com").roles("ADMIN")).with(csrf())
                        .param("maDot", "dgg-moi")
                        .param("tenDot", "Đợt giảm giá mới")
                        .param("kieuGiamGia", "AMOUNT")
                        .param("giaTriGiam", "300000")
                        .param("ngayBatDau", from)
                        .param("ngayKetThuc", to)
                        .param("trangThai", "true")
                        .param("idSanPhams", sanPham.getId().toString())
                        .param("idSanPhamChiTiets", sanPhamChiTiet.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dot-giam-gia"));

        DotGiamGia updated = dotGiamGiaRepository.findById(campaign.getId()).orElseThrow();
        assertThat(updated.getMaDot()).isEqualTo("DGG-MOI");
        assertThat(updated.getGiaTriGiam()).isEqualByComparingTo("300000");

        mockMvc.perform(post("/admin/dot-giam-gia/{id}/xoa", campaign.getId())
                        .with(user("admin@test.com").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dot-giam-gia"));
        assertThat(dotGiamGiaRepository.findById(campaign.getId())).isEmpty();
    }
}
