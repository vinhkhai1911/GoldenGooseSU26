package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class MaGiamGiaCrudTests {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private MaGiamGiaRepository maGiamGiaRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private HoaDonChiTietRepository hoaDonChiTietRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
    void adminCanOpenDiscountPages() throws Exception {
        MaGiamGia discount = createDiscount("OPEN10");

        mockMvc.perform(get("/admin/ma-giam-gia")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/ma-giam-gia/index"));

        mockMvc.perform(get("/admin/ma-giam-gia/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/ma-giam-gia/form"));

        mockMvc.perform(get("/admin/ma-giam-gia/{id}/sua", discount.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/ma-giam-gia/form"));
    }

    @Test
    void adminCanCreateUpdateAndDeleteDiscount() throws Exception {
        String start = LocalDateTime.now().minusDays(1).format(DATE_TIME_FORMATTER);
        String end = LocalDateTime.now().plusDays(7).format(DATE_TIME_FORMATTER);

        mockMvc.perform(post("/admin/ma-giam-gia/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("maCode", "sale10")
                        .param("kieuGiamGia", "PERCENT")
                        .param("giaTriGiam", "10")
                        .param("giaTriGiamToiDa", "300000")
                        .param("giaTriToiThieu", "1000000")
                        .param("soLuong", "50")
                        .param("ngayBatDau", start)
                        .param("ngayKetThuc", end)
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/ma-giam-gia"));

        MaGiamGia created = maGiamGiaRepository.findAll().get(0);
        assertThat(created.getMaCode()).isEqualTo("SALE10");
        assertThat(created.getKieuGiamGia()).isEqualTo("PERCENT");
        assertThat(created.getGiaTriGiam()).isEqualByComparingTo(new BigDecimal("10"));

        mockMvc.perform(post("/admin/ma-giam-gia/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("maCode", "sale200k")
                        .param("kieuGiamGia", "AMOUNT")
                        .param("giaTriGiam", "200000")
                        .param("giaTriGiamToiDa", "999999")
                        .param("giaTriToiThieu", "1500000")
                        .param("soLuong", "80")
                        .param("ngayBatDau", start)
                        .param("ngayKetThuc", end)
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/ma-giam-gia"));

        MaGiamGia updated = maGiamGiaRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getMaCode()).isEqualTo("SALE200K");
        assertThat(updated.getKieuGiamGia()).isEqualTo("AMOUNT");
        assertThat(updated.getGiaTriGiam()).isEqualByComparingTo(new BigDecimal("200000"));
        assertThat(updated.getGiaTriGiamToiDa()).isNull();

        mockMvc.perform(post("/admin/ma-giam-gia/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/ma-giam-gia"));

        assertThat(maGiamGiaRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminCannotCreateDuplicatedDiscountCode() throws Exception {
        createDiscount("DUPLICATE10");
        String start = LocalDateTime.now().minusDays(1).format(DATE_TIME_FORMATTER);
        String end = LocalDateTime.now().plusDays(7).format(DATE_TIME_FORMATTER);

        mockMvc.perform(post("/admin/ma-giam-gia/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("maCode", "duplicate10")
                        .param("kieuGiamGia", "PERCENT")
                        .param("giaTriGiam", "10")
                        .param("giaTriGiamToiDa", "300000")
                        .param("giaTriToiThieu", "1000000")
                        .param("soLuong", "50")
                        .param("ngayBatDau", start)
                        .param("ngayKetThuc", end)
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/ma-giam-gia/them"))
                .andExpect(flash().attribute("error", "Mã code đã tồn tại."));

        assertThat(maGiamGiaRepository.findAll()).hasSize(1);
    }

    @Test
    void expiredVoucherCanBeDeletedAfterItWasUsed() throws Exception {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS lich_su_su_dung_ma_giam_gia (id_ls INT, id_ma_giam_gia INT)");
        MaGiamGia expired = createDiscount("EXPIREDUSED");
        expired.setNgayKetThuc(LocalDateTime.now().minusMinutes(1));
        expired = maGiamGiaRepository.save(expired);

        com.example.datn_su26.entity.HoaDon invoice = new com.example.datn_su26.entity.HoaDon();
        invoice.setMaGiamGia(expired);
        invoice.setTongTien(new BigDecimal("1000000"));
        invoice = hoaDonRepository.save(invoice);

        mockMvc.perform(post("/admin/ma-giam-gia/{id}/xoa", expired.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/ma-giam-gia"));

        assertThat(maGiamGiaRepository.findById(expired.getId())).isEmpty();
        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getMaGiamGia()).isNull();
    }

    private MaGiamGia createDiscount(String code) {
        MaGiamGia discount = new MaGiamGia();
        discount.setMaCode(code);
        discount.setKieuGiamGia("PERCENT");
        discount.setGiaTriGiam(new BigDecimal("10"));
        discount.setGiaTriGiamToiDa(new BigDecimal("300000"));
        discount.setGiaTriToiThieu(new BigDecimal("1000000"));
        discount.setSoLuong(100);
        discount.setSoLuongDaDung(0);
        discount.setNgayBatDau(LocalDateTime.now().minusDays(1));
        discount.setNgayKetThuc(LocalDateTime.now().plusDays(7));
        discount.setTrangThai(true);
        return maGiamGiaRepository.save(discount);
    }

    private void cleanData() {
        hoaDonChiTietRepository.deleteAll();
        hoaDonRepository.deleteAll();
        maGiamGiaRepository.deleteAll();
    }
}
