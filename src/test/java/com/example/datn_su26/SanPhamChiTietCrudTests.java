package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.KichThuocRepository;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.repository.MauSacRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import java.math.BigDecimal;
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
class SanPhamChiTietCrudTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    @Autowired
    private KichThuocRepository kichThuocRepository;

    @Autowired
    private MauSacRepository mauSacRepository;

    @Autowired
    private KieuDangRepository kieuDangRepository;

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
    void adminCanCreateUpdateAndDeleteProductDetail() throws Exception {
        TestData data = createTestData();
        KichThuoc newSize = createSize("41");

        mockMvc.perform(post("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", data.kichThuoc().getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "25")
                        .param("giaBan", "2700000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet"));

        SanPhamChiTiet created = sanPhamChiTietRepository.findAll().get(0);
        assertThat(created.getSanPham().getId()).isEqualTo(data.sanPham().getId());
        assertThat(created.getKichThuoc().getId()).isEqualTo(data.kichThuoc().getId());
        assertThat(created.getMauSac().getId()).isEqualTo(data.mauSac().getId());
        assertThat(created.getKieuDang().getId()).isEqualTo(data.kieuDang().getId());
        assertThat(created.getSoLuong()).isEqualTo(25);
        assertThat(created.getGiaBan()).isEqualByComparingTo(new BigDecimal("2700000"));
        assertThat(created.getTrangThai()).isTrue();

        mockMvc.perform(post("/admin/san-pham-chi-tiet/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", newSize.getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "18")
                        .param("giaBan", "2800000")
                        .param("trangThai", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet"));

        SanPhamChiTiet updated = sanPhamChiTietRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getKichThuoc().getId()).isEqualTo(newSize.getId());
        assertThat(updated.getSoLuong()).isEqualTo(18);
        assertThat(updated.getGiaBan()).isEqualByComparingTo(new BigDecimal("2800000"));
        assertThat(updated.getTrangThai()).isFalse();

        mockMvc.perform(post("/admin/san-pham-chi-tiet/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet"));

        assertThat(sanPhamChiTietRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminCanOpenProductDetailPages() throws Exception {
        TestData data = createTestData();
        createProductDetail(data.sanPham(), data.kichThuoc(), data.mauSac(), data.kieuDang());

        mockMvc.perform(get("/admin/san-pham-chi-tiet")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham-chi-tiet/index"))
                .andExpect(content().string(containsString("2,500,000")))
                .andExpect(content().string(containsString("2,700,000")));

        mockMvc.perform(get("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/san-pham-chi-tiet/form"));
    }

    @Test
    void adminCannotCreateDuplicateProductDetailVariant() throws Exception {
        TestData data = createTestData();
        createProductDetail(data.sanPham(), data.kichThuoc(), data.mauSac(), data.kieuDang());

        mockMvc.perform(post("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", data.kichThuoc().getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "5")
                        .param("giaBan", "2600000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet/them"))
                .andExpect(flash().attribute(
                        "error",
                        "Sản phẩm chi tiết với size, màu sắc và kiểu dáng này đã tồn tại."));

        assertThat(sanPhamChiTietRepository.findAll()).hasSize(1);
    }

    @Test
    void adminCannotCreateProductDetailWhenNumberBindingFails() throws Exception {
        TestData data = createTestData();

        mockMvc.perform(post("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", data.kichThuoc().getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "khong-phai-so")
                        .param("giaBan", "2700000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet/them"))
                .andExpect(flash().attribute(
                        "error",
                        "Dữ liệu nhập không hợp lệ. Vui lòng kiểm tra lại các trường số và lựa chọn."));

        assertThat(sanPhamChiTietRepository.findAll()).isEmpty();
    }

    @Test
    void adminCannotCreateProductDetailWithInvalidQuantityOrPrice() throws Exception {
        TestData data = createTestData();

        mockMvc.perform(post("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", data.kichThuoc().getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "-1")
                        .param("giaBan", "2700000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet/them"))
                .andExpect(flash().attribute("error", "Số lượng không được nhỏ hơn 0."));

        mockMvc.perform(post("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", data.kichThuoc().getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "10")
                        .param("giaBan", "0")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet/them"))
                .andExpect(flash().attribute("error", "Giá bán phải lớn hơn 0."));

        mockMvc.perform(post("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", data.kichThuoc().getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "10")
                        .param("giaBan", data.sanPham().getGiaGoc().toPlainString())
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet/them"))
                .andExpect(flash().attribute("error", "Giá bán phải cao hơn giá gốc."));

        assertThat(sanPhamChiTietRepository.findAll()).isEmpty();
    }

    @Test
    void adminCannotCreateProductDetailWithInactiveSelectedData() throws Exception {
        TestData data = createTestData();
        data.sanPham().setTrangThai(false);
        sanPhamRepository.save(data.sanPham());

        mockMvc.perform(post("/admin/san-pham-chi-tiet/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPham", data.sanPham().getId().toString())
                        .param("idKichThuoc", data.kichThuoc().getId().toString())
                        .param("idMauSac", data.mauSac().getId().toString())
                        .param("idKieuDang", data.kieuDang().getId().toString())
                        .param("soLuong", "10")
                        .param("giaBan", "2700000")
                        .param("trangThai", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/san-pham-chi-tiet/them"))
                .andExpect(flash().attribute("error", "Sản phẩm đã ngừng hoạt động, không thể chọn."));

        assertThat(sanPhamChiTietRepository.findAll()).isEmpty();
    }

    private TestData createTestData() {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setTenDanhMuc("Nike");
        danhMuc.setTrangThai(true);
        DanhMuc savedDanhMuc = danhMucRepository.save(danhMuc);

        SanPham sanPham = new SanPham();
        sanPham.setDanhMuc(savedDanhMuc);
        sanPham.setTenSanPham("Giay Air Jordan 1 High");
        sanPham.setGiaGoc(new BigDecimal("2500000"));
        sanPham.setTrangThai(true);
        SanPham savedSanPham = sanPhamRepository.save(sanPham);

        KichThuoc kichThuoc = createSize("40");
        MauSac mauSac = new MauSac();
        mauSac.setTenMau("Trắng");
        mauSac.setTrangThai(true);
        MauSac savedMauSac = mauSacRepository.save(mauSac);

        KieuDang kieuDang = new KieuDang();
        kieuDang.setTenKieuDang("Cổ cao");
        kieuDang.setTrangThai(true);
        KieuDang savedKieuDang = kieuDangRepository.save(kieuDang);

        return new TestData(savedSanPham, kichThuoc, savedMauSac, savedKieuDang);
    }

    private KichThuoc createSize(String name) {
        KichThuoc kichThuoc = new KichThuoc();
        kichThuoc.setTenKichThuoc(name);
        kichThuoc.setTrangThai(true);
        return kichThuocRepository.save(kichThuoc);
    }

    private SanPhamChiTiet createProductDetail(
            SanPham sanPham,
            KichThuoc kichThuoc,
            MauSac mauSac,
            KieuDang kieuDang) {
        SanPhamChiTiet sanPhamChiTiet = new SanPhamChiTiet();
        sanPhamChiTiet.setSanPham(sanPham);
        sanPhamChiTiet.setKichThuoc(kichThuoc);
        sanPhamChiTiet.setMauSac(mauSac);
        sanPhamChiTiet.setKieuDang(kieuDang);
        sanPhamChiTiet.setSoLuong(10);
        sanPhamChiTiet.setGiaBan(new BigDecimal("2700000"));
        sanPhamChiTiet.setTrangThai(true);
        return sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    private void cleanData() {
        sanPhamChiTietRepository.deleteAll();
        hinhAnhSanPhamRepository.deleteAll();
        sanPhamRepository.deleteAll();
        danhMucRepository.deleteAll();
        kichThuocRepository.deleteAll();
        mauSacRepository.deleteAll();
        kieuDangRepository.deleteAll();
    }

    private record TestData(SanPham sanPham, KichThuoc kichThuoc, MauSac mauSac, KieuDang kieuDang) {
    }
}
