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

import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.GioHangRepository;
import com.example.datn_su26.repository.KichThuocRepository;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.repository.MauSacRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import java.math.BigDecimal;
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
class GioHangCrudTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private GioHangChiTietRepository gioHangChiTietRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private KichThuocRepository kichThuocRepository;

    @Autowired
    private MauSacRepository mauSacRepository;

    @Autowired
    private KieuDangRepository kieuDangRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
    void adminCanCreateUpdateAndDeleteCart() throws Exception {
        NguoiDung customer = createCustomer("cart-customer@example.com", true);

        mockMvc.perform(post("/admin/gio-hang/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("trangThai", "DANG_SU_DUNG"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang"));

        GioHang created = gioHangRepository.findAll().get(0);
        assertThat(created.getNguoiDung().getId()).isEqualTo(customer.getId());
        assertThat(created.getTrangThai()).isEqualTo("DANG_SU_DUNG");

        mockMvc.perform(post("/admin/gio-hang/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("trangThai", "HUY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang"));

        assertThat(gioHangRepository.findById(created.getId()).orElseThrow().getTrangThai()).isEqualTo("HUY");

        mockMvc.perform(post("/admin/gio-hang/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang"));

        assertThat(gioHangRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminCanOpenCartPages() throws Exception {
        mockMvc.perform(get("/admin/gio-hang")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/gio-hang/index"));

        mockMvc.perform(get("/admin/gio-hang/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/gio-hang/form"));
    }

    @Test
    void adminCannotCreateInvalidOrDuplicateActiveCart() throws Exception {
        NguoiDung customer = createCustomer("duplicate-cart@example.com", true);
        createCart(customer, "DANG_SU_DUNG");

        mockMvc.perform(post("/admin/gio-hang/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("trangThai", "DANG_SU_DUNG"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/them"))
                .andExpect(flash().attribute("error", "Khách hàng đã có giỏ hàng đang sử dụng."));

        NguoiDung lockedCustomer = createCustomer("locked-cart@example.com", false);
        mockMvc.perform(post("/admin/gio-hang/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", lockedCustomer.getId().toString())
                        .param("trangThai", "DANG_SU_DUNG"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/them"))
                .andExpect(flash().attribute("error", "Khách hàng đang bị khóa, không thể tạo hoặc cập nhật giỏ hàng."));

        assertThat(gioHangRepository.findAll()).hasSize(1);
    }

    @Test
    void adminCanCreateUpdateAndDeleteCartDetail() throws Exception {
        NguoiDung customer = createCustomer("cart-detail@example.com", true);
        GioHang cart = createCart(customer, "DANG_SU_DUNG");
        ProductDetailData firstDetail = createProductDetail("Giay Test 1", "40", 10);
        ProductDetailData secondDetail = createProductDetail("Giay Test 2", "41", 8);

        mockMvc.perform(post("/admin/gio-hang/{id}/chi-tiet/them", cart.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", firstDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/" + cart.getId() + "/chi-tiet"));

        GioHangChiTiet created = gioHangChiTietRepository.findByGioHangOrderByIdDesc(cart).get(0);
        assertThat(created.getSanPhamChiTiet().getId()).isEqualTo(firstDetail.sanPhamChiTiet().getId());
        assertThat(created.getSoLuong()).isEqualTo(2);
        assertThat(sanPhamChiTietRepository.findById(firstDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(8);

        mockMvc.perform(post("/admin/gio-hang/{id}/chi-tiet/{idChiTiet}/sua", cart.getId(), created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", secondDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/" + cart.getId() + "/chi-tiet"));

        GioHangChiTiet updated = gioHangChiTietRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getSanPhamChiTiet().getId()).isEqualTo(secondDetail.sanPhamChiTiet().getId());
        assertThat(updated.getSoLuong()).isEqualTo(3);
        assertThat(sanPhamChiTietRepository.findById(firstDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(10);
        assertThat(sanPhamChiTietRepository.findById(secondDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(5);

        mockMvc.perform(post("/admin/gio-hang/{id}/chi-tiet/{idChiTiet}/xoa", cart.getId(), created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/" + cart.getId() + "/chi-tiet"));

        assertThat(gioHangChiTietRepository.findById(created.getId())).isEmpty();
        assertThat(sanPhamChiTietRepository.findById(secondDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(8);
    }

    @Test
    void adminDeleteActiveCartRestoresReservedProductStock() throws Exception {
        NguoiDung customer = createCustomer("cart-restore@example.com", true);
        GioHang cart = createCart(customer, "DANG_SU_DUNG");
        ProductDetailData productDetail = createProductDetail("Giay Cart Restore", "42", 10);

        mockMvc.perform(post("/admin/gio-hang/{id}/chi-tiet/them", cart.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/" + cart.getId() + "/chi-tiet"));

        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(6);

        mockMvc.perform(post("/admin/gio-hang/{id}/xoa", cart.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang"));

        assertThat(gioHangRepository.findById(cart.getId())).isEmpty();
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(10);
    }

    @Test
    void adminCannotCreateInvalidCartDetail() throws Exception {
        NguoiDung customer = createCustomer("invalid-detail@example.com", true);
        GioHang cart = createCart(customer, "DANG_SU_DUNG");
        ProductDetailData productDetail = createProductDetail("Giay Test 1", "40", 5);
        GioHangChiTiet existing = createCartDetail(cart, productDetail.sanPhamChiTiet(), 1);

        mockMvc.perform(post("/admin/gio-hang/{id}/chi-tiet/them", cart.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/" + cart.getId() + "/chi-tiet/them"))
                .andExpect(flash().attribute("error", "Sản phẩm chi tiết này đã có trong giỏ hàng."));

        ProductDetailData anotherDetail = createProductDetail("Giay Test 2", "41", 3);
        mockMvc.perform(post("/admin/gio-hang/{id}/chi-tiet/{idChiTiet}/sua", cart.getId(), existing.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", anotherDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/" + cart.getId() + "/chi-tiet/" + existing.getId() + "/sua"))
                .andExpect(flash().attribute("error", "Số lượng trong giỏ không được vượt quá tồn kho."));

        GioHang canceledCart = createCart(createCustomer("canceled-cart@example.com", true), "HUY");
        mockMvc.perform(post("/admin/gio-hang/{id}/chi-tiet/them", canceledCart.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", anotherDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/gio-hang/" + canceledCart.getId() + "/chi-tiet/them"))
                .andExpect(flash().attribute("error", "Chỉ được chỉnh sửa chi tiết của giỏ hàng đang sử dụng."));
    }

    private NguoiDung createCustomer(String email, boolean active) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG"));
        nguoiDung.setHoTen("Khach Hang Test");
        nguoiDung.setEmail(email);
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(active);
        return nguoiDungRepository.save(nguoiDung);
    }

    private GioHang createCart(NguoiDung customer, String status) {
        GioHang gioHang = new GioHang();
        gioHang.setNguoiDung(customer);
        gioHang.setTrangThai(status);
        return gioHangRepository.save(gioHang);
    }

    private GioHangChiTiet createCartDetail(GioHang cart, SanPhamChiTiet productDetail, int quantity) {
        GioHangChiTiet item = new GioHangChiTiet();
        item.setGioHang(cart);
        item.setSanPhamChiTiet(productDetail);
        item.setSoLuong(quantity);
        return gioHangChiTietRepository.save(item);
    }

    private ProductDetailData createProductDetail(String productName, String sizeName, int stock) {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setTenDanhMuc(productName + " Brand");
        danhMuc.setTrangThai(true);
        DanhMuc savedDanhMuc = danhMucRepository.save(danhMuc);

        SanPham sanPham = new SanPham();
        sanPham.setDanhMuc(savedDanhMuc);
        sanPham.setTenSanPham(productName);
        sanPham.setGiaGoc(new BigDecimal("2000000"));
        sanPham.setTrangThai(true);
        SanPham savedSanPham = sanPhamRepository.save(sanPham);

        KichThuoc kichThuoc = new KichThuoc();
        kichThuoc.setTenKichThuoc(sizeName);
        kichThuoc.setTrangThai(true);
        KichThuoc savedKichThuoc = kichThuocRepository.save(kichThuoc);

        MauSac mauSac = new MauSac();
        mauSac.setTenMau(productName + " Trắng");
        mauSac.setTrangThai(true);
        MauSac savedMauSac = mauSacRepository.save(mauSac);

        KieuDang kieuDang = new KieuDang();
        kieuDang.setTenKieuDang(productName + " Cổ cao");
        kieuDang.setTrangThai(true);
        KieuDang savedKieuDang = kieuDangRepository.save(kieuDang);

        SanPhamChiTiet sanPhamChiTiet = new SanPhamChiTiet();
        sanPhamChiTiet.setSanPham(savedSanPham);
        sanPhamChiTiet.setKichThuoc(savedKichThuoc);
        sanPhamChiTiet.setMauSac(savedMauSac);
        sanPhamChiTiet.setKieuDang(savedKieuDang);
        sanPhamChiTiet.setSoLuong(stock);
        sanPhamChiTiet.setGiaBan(new BigDecimal("2500000"));
        sanPhamChiTiet.setTrangThai(true);
        return new ProductDetailData(sanPhamChiTietRepository.save(sanPhamChiTiet));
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

    private void cleanData() {
        gioHangChiTietRepository.deleteAll();
        gioHangRepository.deleteAll();
        sanPhamChiTietRepository.deleteAll();
        sanPhamRepository.deleteAll();
        danhMucRepository.deleteAll();
        kichThuocRepository.deleteAll();
        mauSacRepository.deleteAll();
        kieuDangRepository.deleteAll();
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
        return normalizedRole;
    }

    private record ProductDetailData(SanPhamChiTiet sanPhamChiTiet) {
    }
}
