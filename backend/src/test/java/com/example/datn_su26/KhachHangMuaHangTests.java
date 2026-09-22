package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.DiaChiVanChuyen;
import com.example.datn_su26.entity.GioHang;
import com.example.datn_su26.entity.GioHangChiTiet;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.Huyen;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.Tinh;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.entity.Xa;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.DiaChiVanChuyenRepository;
import com.example.datn_su26.repository.GioHangChiTietRepository;
import com.example.datn_su26.repository.GioHangRepository;
import com.example.datn_su26.repository.HinhAnhSanPhamRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.HuyenRepository;
import com.example.datn_su26.repository.KichThuocRepository;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.MauSacRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.repository.TinhRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import com.example.datn_su26.repository.XaRepository;
import com.example.datn_su26.util.ThanhToanOptions;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class KhachHangMuaHangTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private GioHangChiTietRepository gioHangChiTietRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private HoaDonChiTietRepository hoaDonChiTietRepository;

    @Autowired
    private DiaChiVanChuyenRepository diaChiVanChuyenRepository;

    @Autowired
    private MaGiamGiaRepository maGiamGiaRepository;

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

    @Autowired
    private TinhRepository tinhRepository;

    @Autowired
    private HuyenRepository huyenRepository;

    @Autowired
    private XaRepository xaRepository;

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
    void customerDashboardRedirectsToShoppingPage() throws Exception {
        NguoiDung customer = createCustomer("buyer-dashboard@example.com");

        mockMvc.perform(get("/dashboard").with(customerAuth(customer)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"));

        mockMvc.perform(get("/khach-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/dashboard"));
    }

    @Test
    void storefrontShowsActiveProductWithoutSaleVariant() throws Exception {
        NguoiDung customer = createCustomer("buyer-visible-product@example.com");
        createProductDetail("Giay Co Bien The", "40", 8, "2500000");
        createProductWithoutVariant("Giay Chua Bien The", "Brand Chua Bien The", "1800000");

        mockMvc.perform(get("/mua-hang/san-pham"))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/public-shop"))
                .andExpect(content().string(containsString("Giay Chua Bien The")))
                .andExpect(content().string(containsString("1,800,000")));

        mockMvc.perform(get("/khach-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/dashboard"))
                .andExpect(model().attribute("products", everyItem(instanceOf(SanPham.class))))
                .andExpect(content().string(containsString("Giay Chua Bien The")))
                .andExpect(content().string(containsString("1,800,000")));
    }

    @Test
    void guestCanOpenProductDetailAndAddToCartWithoutLogin() throws Exception {
        String clientKey = "guest-product-detail";
        SanPhamChiTiet productDetail = createProductDetail("Giay Guest Product Detail", "40", 10, "2500000");
        Integer productId = productDetail.getSanPham().getId();

        mockMvc.perform(get("/mua-hang/san-pham/{id}", productId)
                        .param("clientKey", clientKey))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/product-detail"))
                .andExpect(content().string(containsString("Giay Guest Product Detail")))
                .andExpect(content().string(containsString("Tồn kho: 10 sản phẩm")))
                .andExpect(content().string(containsString("name=\"clientKey\"")));

        mockMvc.perform(post("/khach-hang/gio-hang/them")
                        .with(csrf())
                        .param("clientKey", clientKey)
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang?clientKey=" + clientKey));

        GioHang cart = gioHangRepository.findFirstByClientKeyAndTrangThaiIgnoreCase(clientKey, "DANG_SU_DUNG")
                .orElseThrow();
        assertThat(cart.getNguoiDung()).isNull();
    }

    @Test
    void productScopeDiscountIsStoredInCartUnitPrice() throws Exception {
        String clientKey = "guest-product-discount";
        SanPhamChiTiet productDetail = createProductDetail("Giay Product Discount", "42", 10, "4000000");
        MaGiamGia discount = createDiscount("PRODUCT10", "PERCENT", "10", "50000", "5000000");
        discount.setPhamViApDung("SAN_PHAM");
        discount.setSanPhamChiTiets(java.util.Set.of(productDetail));
        maGiamGiaRepository.save(discount);

        mockMvc.perform(post("/khach-hang/gio-hang/them")
                        .with(csrf())
                        .param("clientKey", clientKey)
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang?clientKey=" + clientKey));

        GioHang cart = gioHangRepository.findFirstByClientKeyAndTrangThaiIgnoreCase(clientKey, "DANG_SU_DUNG")
                .orElseThrow();
        GioHangChiTiet item = gioHangChiTietRepository.findByGioHangOrderByIdDesc(cart).get(0);
        assertThat(item.getDonGia()).isEqualByComparingTo("3950000");
        assertThat(item.getThanhTien()).isEqualByComparingTo("7900000");

        discount.setNgayKetThuc(LocalDateTime.now().minusMinutes(1));
        maGiamGiaRepository.save(discount);
        mockMvc.perform(post("/khach-hang/dat-hang")
                        .with(csrf())
                        .param("clientKey", clientKey))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang?clientKey=" + clientKey))
                .andExpect(flash().attribute("error", containsString("Mã giảm giá sản phẩm đã hết hạn hoặc hết lượt sử dụng")));

        mockMvc.perform(get("/khach-hang/gio-hang").param("clientKey", clientKey))
                .andExpect(status().isOk())
                .andExpect(model().attribute("productDiscountIssue",
                        containsString("Mã giảm giá sản phẩm đã hết hạn hoặc hết lượt sử dụng")));
        discount.setNgayKetThuc(LocalDateTime.now().plusDays(1));
        maGiamGiaRepository.save(discount);
        mockMvc.perform(post("/khach-hang/dat-hang")
                        .with(csrf())
                        .param("clientKey", clientKey))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang?clientKey=" + clientKey))
                .andExpect(flash().attribute("error", containsString("Giá sản phẩm đã thay đổi do mã giảm giá")));
    }

    @Test
    void customerCanAddUpdateAndRemoveCartItem() throws Exception {
        NguoiDung customer = createCustomer("buyer-cart@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Cart", "40", 10, "2500000");

        mockMvc.perform(post("/khach-hang/gio-hang/them")
                        .with(customerAuth(customer))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"));

        GioHang cart = gioHangRepository.findFirstByNguoiDungAndTrangThaiIgnoreCase(customer, "DANG_SU_DUNG")
                .orElseThrow();
        GioHangChiTiet item = gioHangChiTietRepository.findByGioHangOrderByIdDesc(cart).get(0);
        assertThat(item.getSanPhamChiTiet().getId()).isEqualTo(productDetail.getId());
        assertThat(item.getSoLuong()).isEqualTo(2);
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);

        mockMvc.perform(post("/khach-hang/gio-hang/{id}/cap-nhat", item.getId())
                        .with(customerAuth(customer))
                        .with(csrf())
                        .param("soLuong", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"));

        assertThat(gioHangChiTietRepository.findById(item.getId()).orElseThrow().getSoLuong()).isEqualTo(4);
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);

        mockMvc.perform(post("/khach-hang/gio-hang/{id}/xoa", item.getId())
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"));

        assertThat(gioHangChiTietRepository.findById(item.getId())).isEmpty();
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);
    }

    @Test
    void customerCartPageShowsShippingAddressFields() throws Exception {
        NguoiDung customer = createCustomer("buyer-cart-shipping@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Cart Shipping", "39", 10, "2500000");
        createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(get("/khach-hang/gio-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/gio-hang"))
                .andExpect(content().string(containsString("Tỉnh/Thành phố giao hàng")))
                .andExpect(content().string(containsString("Dịch Vọng")))
                .andExpect(content().string(containsString("Thanh toán khi nhận hàng")))
                .andExpect(content().string(containsString("Thanh toán QR")))
                .andExpect(content().string(not(containsString("VNPay"))))
                .andExpect(content().string(not(containsString("MoMo"))))
                .andExpect(content().string(containsString("30,000 đ")));
    }

    @Test
    void customerCheckoutCreatesInvoiceWithoutReducingStock() throws Exception {
        NguoiDung customer = createCustomer("buyer-checkout@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Checkout", "41", 10, "3100000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 2);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), shippingWard)
                        .param("luuDiaChiMoi", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        assertThat(invoice.getTrangThaiDon()).isEqualTo("CHO_XAC_NHAN");
        assertThat(invoice.getMaGiamGia()).isNull();
        assertThat(invoice.getXaGiaoHang().getId()).isEqualTo(shippingWard.getId());
        assertThat(invoice.getDiaChiGiaoHang()).isEqualTo("Số 1 Trần Thái Tông");
        assertThat(invoice.getPhiVanChuyen()).isEqualByComparingTo(new BigDecimal("30000"));
        assertThat(invoice.getTongTien()).isEqualByComparingTo(new BigDecimal("6230000"));
        assertThat(invoice.getPhuongThucThanhToan()).isEqualTo(ThanhToanOptions.CASH);
        assertThat(invoice.getTrangThaiThanhToan()).isEqualTo(ThanhToanOptions.UNPAID);
        assertThat(invoice.getMaThanhToan()).isNull();

        mockMvc.perform(get("/khach-hang/don-hang/{id}", invoice.getId()).with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/don-hang-chi-tiet"))
                .andExpect(content().string(containsString("Địa chỉ giao hàng")))
                .andExpect(content().string(containsString("Phí vận chuyển")))
                .andExpect(content().string(containsString("Thanh toán khi nhận hàng")))
                .andExpect(content().string(containsString("6,230,000")))
                .andExpect(content().string(containsString("Hủy đơn hàng")));

        mockMvc.perform(get("/khach-hang/don-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/don-hang"))
                .andExpect(content().string(containsString("Hủy đơn")));

        HoaDonChiTiet invoiceItem = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(invoice).get(0);
        assertThat(invoiceItem.getSanPhamChiTiet().getId()).isEqualTo(productDetail.getId());
        assertThat(invoiceItem.getSoLuong()).isEqualTo(2);
        assertThat(invoiceItem.getGia()).isEqualByComparingTo(new BigDecimal("3100000"));
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DA_DAT_HANG");
    }

    @Test
    void customerCheckoutSavesShippingAddressAndPrefillsNextCart() throws Exception {
        NguoiDung customer = createCustomer("buyer-saved-address@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Saved Address", "41", 10, "3100000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), shippingWard)
                        .param("luuDiaChiMoi", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        DiaChiVanChuyen savedAddress = diaChiVanChuyenRepository
                .findFirstByNguoiDungAndTrangThaiTrueOrderByIdDesc(customer)
                .orElseThrow();
        assertThat(savedAddress.getXa().getId()).isEqualTo(shippingWard.getId());
        assertThat(savedAddress.getDiaChiChiTiet()).isEqualTo("Số 1 Trần Thái Tông");
        assertThat(savedAddress.isDangHoatDong()).isTrue();

        GioHang nextCart = createCart(customer);
        createCartItem(nextCart, productDetail, 1);

        mockMvc.perform(get("/khach-hang/gio-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/gio-hang"))
                .andExpect(model().attribute("selectedTinhId", shippingWard.getHuyen().getTinh().getId()))
                .andExpect(model().attribute("selectedHuyenId", shippingWard.getHuyen().getId()))
                .andExpect(model().attribute("selectedXaId", shippingWard.getId()))
                .andExpect(model().attribute("diaChiGiaoHangValue", "Số 1 Trần Thái Tông"))
                .andExpect(model().attribute("savedShippingAddress", instanceOf(DiaChiVanChuyen.class)))
                .andExpect(model().attribute("savedShippingAddresses", hasSize(1)))
                .andExpect(content().string(containsString("Địa chỉ nhận hàng")))
                .andExpect(content().string(containsString("Thay đổi")))
                .andExpect(content().string(containsString("Mỗi địa chỉ giao hàng mới sẽ được lưu lại cho các lần mua sau")));
    }

    @Test
    void customerCheckoutDoesNotSaveNewShippingAddressUnlessCustomerAgrees() throws Exception {
        NguoiDung customer = createCustomer("buyer-does-not-save-address@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Unsaved Address", "41", 10, "3100000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        assertThat(diaChiVanChuyenRepository.findByNguoiDungOrderByIdDesc(customer)).isEmpty();
        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        assertThat(invoice.getXaGiaoHang().getId()).isEqualTo(shippingWard.getId());
        assertThat(invoice.getDiaChiGiaoHang()).isEqualTo("Số 1 Trần Thái Tông");
    }

    @Test
    void customerCheckoutCanSaveMultipleShippingAddressesAndPrefillsLatest() throws Exception {
        NguoiDung customer = createCustomer("buyer-multiple-addresses@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Multiple Address", "41", 10, "3100000");
        Xa firstWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        Xa secondWard = createShippingWard("Hà Nội", "Đống Đa", "Ô Chợ Dừa");
        GioHang firstCart = createCart(customer);
        createCartItem(firstCart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), firstWard, "Số 1 Trần Thái Tông")
                        .param("luuDiaChiMoi", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        GioHang secondCart = createCart(customer);
        createCartItem(secondCart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), secondWard, "Số 2 Nguyễn Trãi")
                        .param("luuDiaChiMoi", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        var savedAddresses = diaChiVanChuyenRepository.findByNguoiDungOrderByIdDesc(customer);
        assertThat(savedAddresses).hasSize(2).allMatch(DiaChiVanChuyen::isDangHoatDong);
        assertThat(savedAddresses)
                .extracting(DiaChiVanChuyen::getDiaChiChiTiet)
                .containsExactly("Số 2 Nguyễn Trãi", "Số 1 Trần Thái Tông");

        GioHang latestCart = createCart(customer);
        createCartItem(latestCart, productDetail, 1);

        mockMvc.perform(get("/khach-hang/gio-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/gio-hang"))
                .andExpect(model().attribute("selectedTinhId", secondWard.getHuyen().getTinh().getId()))
                .andExpect(model().attribute("selectedHuyenId", secondWard.getHuyen().getId()))
                .andExpect(model().attribute("selectedXaId", secondWard.getId()))
                .andExpect(model().attribute("diaChiGiaoHangValue", "Số 2 Nguyễn Trãi"))
                .andExpect(model().attribute("savedShippingAddresses", hasSize(2)))
                .andExpect(content().string(containsString("Địa chỉ nhận hàng")))
                .andExpect(content().string(containsString("Thay đổi")))
                .andExpect(content().string(containsString("Nhập địa chỉ mới")))
                .andExpect(content().string(containsString("Bạn có muốn lưu địa chỉ này cho lần mua sau không?")))
                .andExpect(content().string(containsString("Sửa")))
                .andExpect(content().string(containsString("Xóa")))
                .andExpect(content().string(containsString("Số 1 Trần Thái Tông")))
                .andExpect(content().string(containsString("Số 2 Nguyễn Trãi")));
    }

    @Test
    void customerCanCreateUpdateAndDeleteSavedShippingAddress() throws Exception {
        NguoiDung customer = createCustomer("buyer-address-crud@example.com");
        Xa firstWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        Xa secondWard = createShippingWard("Hà Nội", "Đống Đa", "Ô Chợ Dừa");

        mockMvc.perform(withShippingAddress(post("/khach-hang/dia-chi/them")
                        .with(customerAuth(customer))
                        .with(csrf()), firstWard, "Số 10 Xuân Thủy"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"))
                .andExpect(flash().attribute("success", "Đã lưu địa chỉ nhận hàng."));

        DiaChiVanChuyen savedAddress = diaChiVanChuyenRepository
                .findFirstByNguoiDungAndTrangThaiTrueOrderByIdDesc(customer)
                .orElseThrow();
        assertThat(savedAddress.getDiaChiChiTiet()).isEqualTo("Số 10 Xuân Thủy");
        assertThat(savedAddress.getXa().getId()).isEqualTo(firstWard.getId());

        mockMvc.perform(withShippingAddress(post("/khach-hang/dia-chi/cap-nhat")
                        .with(customerAuth(customer))
                        .with(csrf())
                        .param("idDiaChi", savedAddress.getId().toString()), secondWard, "Số 22 Tây Sơn"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"))
                .andExpect(flash().attribute("success", "Đã cập nhật địa chỉ nhận hàng."));

        DiaChiVanChuyen updatedAddress = diaChiVanChuyenRepository.findById(savedAddress.getId()).orElseThrow();
        assertThat(updatedAddress.getDiaChiChiTiet()).isEqualTo("Số 22 Tây Sơn");
        assertThat(updatedAddress.getXa().getId()).isEqualTo(secondWard.getId());

        mockMvc.perform(post("/khach-hang/dia-chi/{id}/xoa", savedAddress.getId())
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"))
                .andExpect(flash().attribute("success", "Đã xóa địa chỉ nhận hàng."));

        assertThat(diaChiVanChuyenRepository.findById(savedAddress.getId()).orElseThrow().isDangHoatDong()).isFalse();

        mockMvc.perform(get("/khach-hang/gio-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("savedShippingAddresses", hasSize(0)));
    }

    @Test
    void customerCannotUpdateAnotherCustomersShippingAddress() throws Exception {
        NguoiDung owner = createCustomer("buyer-address-owner@example.com");
        NguoiDung otherCustomer = createCustomer("buyer-address-other@example.com");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");

        mockMvc.perform(withShippingAddress(post("/khach-hang/dia-chi/them")
                        .with(customerAuth(owner))
                        .with(csrf()), shippingWard, "Số 10 Xuân Thủy"))
                .andExpect(status().is3xxRedirection());
        DiaChiVanChuyen savedAddress = diaChiVanChuyenRepository
                .findFirstByNguoiDungAndTrangThaiTrueOrderByIdDesc(owner)
                .orElseThrow();

        mockMvc.perform(withShippingAddress(post("/khach-hang/dia-chi/cap-nhat")
                        .with(customerAuth(otherCustomer))
                        .with(csrf())
                        .param("idDiaChi", savedAddress.getId().toString()), shippingWard, "Số 99 Không Hợp Lệ"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Không tìm thấy địa chỉ nhận hàng của bạn."));

        assertThat(diaChiVanChuyenRepository.findById(savedAddress.getId()).orElseThrow().getDiaChiChiTiet())
                .isEqualTo("Số 10 Xuân Thủy");
    }

    @Test
    void customerCheckoutWithQrCreatesUnpaidPaymentCodeAndQrOnOrderDetail() throws Exception {
        NguoiDung customer = createCustomer("buyer-qr@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay QR Checkout", "41", 10, "3100000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf())
                        .param("phuongThucThanhToan", ThanhToanOptions.QR_CODE), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        assertThat(invoice.getPhuongThucThanhToan()).isEqualTo(ThanhToanOptions.QR_CODE);
        assertThat(invoice.getTrangThaiThanhToan()).isEqualTo(ThanhToanOptions.UNPAID);
        assertThat(invoice.getMaThanhToan()).isEqualTo("GG" + invoice.getId() + "-" + ThanhToanOptions.QR_CODE);
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DA_DAT_HANG");

        mockMvc.perform(get("/khach-hang/don-hang/{id}", invoice.getId()).with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/don-hang-chi-tiet"))
                .andExpect(content().string(containsString("Thanh toán QR")))
                .andExpect(content().string(containsString("Chưa thanh toán")))
                .andExpect(content().string(containsString("QR thanh toán đơn hàng")));
    }

    @Test
    void customerCheckoutCanSelectDiscountCode() throws Exception {
        NguoiDung customer = createCustomer("buyer-discount@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Discount Checkout", "42", 10, "3100000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        MaGiamGia discount = createDiscount("SALE10", "PERCENT", "10", "300000", "1000000");
        discount.setSoLuong(1);
        discount = maGiamGiaRepository.save(discount);
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 2);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf())
                        .param("idMaGiamGia", discount.getId().toString()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        assertThat(invoice.getMaGiamGia().getId()).isEqualTo(discount.getId());
        assertThat(invoice.getTongTien()).isEqualByComparingTo(new BigDecimal("5930000"));
        MaGiamGia usedDiscount = maGiamGiaRepository.findById(discount.getId()).orElseThrow();
        assertThat(usedDiscount.getSoLuongDaDung()).isEqualTo(1);
        assertThat(usedDiscount.getSoLuongConLai()).isZero();
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DA_DAT_HANG");
    }

    @Test
    void customerCartSuggestsBestDiscountCodesButCheckoutDoesNotAutoApply() throws Exception {
        NguoiDung customer = createCustomer("buyer-auto-discount@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Auto Discount", "44", 10, "3100000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        MaGiamGia smallerDiscount = createDiscount("AUTO10", "PERCENT", "10", "300000", "1000000");
        MaGiamGia betterDiscount = createDiscount("AUTO500", "AMOUNT", "500000", null, "1000000");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 2);

        mockMvc.perform(get("/khach-hang/gio-hang").with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/gio-hang"))
                .andExpect(model().attribute("selectedDiscountId", nullValue()))
                .andExpect(content().string(containsString("Gợi ý mã giảm giá tốt nhất")))
                .andExpect(content().string(containsString("AUTO500")))
                .andExpect(content().string(containsString("AUTO10")))
                .andExpect(content().string(containsString("Hệ thống chỉ gợi ý mã tốt nhất")));

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        assertThat(invoice.getMaGiamGia()).isNull();
        assertThat(invoice.getTongTien()).isEqualByComparingTo(new BigDecimal("6230000"));
        assertThat(maGiamGiaRepository.findById(betterDiscount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
        assertThat(maGiamGiaRepository.findById(smallerDiscount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);
    }

    @Test
    void customerCannotUseDiscountBelowMinimumOrderValue() throws Exception {
        NguoiDung customer = createCustomer("buyer-discount-min@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Discount Minimum", "43", 10, "1000000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        MaGiamGia discount = createDiscount("MIN3M", "AMOUNT", "200000", null, "3000000");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf())
                        .param("idMaGiamGia", discount.getId().toString()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"))
                .andExpect(flash().attribute(
                        "error",
                        "Đơn hàng chưa đạt giá trị tối thiểu để dùng mã giảm giá này."));

        assertThat(hoaDonRepository.findByNguoiDungOrderByIdDesc(customer)).isEmpty();
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DANG_SU_DUNG");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);
    }

    @Test
    void customerCheckoutUsesSuburbanShippingFee() throws Exception {
        NguoiDung customer = createCustomer("buyer-suburban-shipping@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Suburban Shipping", "45", 10, "3100000");
        Xa shippingWard = createShippingWard("Hà Nội", "Đông Anh", "Uy Nỗ");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        assertThat(invoice.getPhiVanChuyen()).isEqualByComparingTo(new BigDecimal("50000"));
        assertThat(invoice.getTongTien()).isEqualByComparingTo(new BigDecimal("3150000"));
    }

    @Test
    void guestCanAddCartAndCartPageRequiresContactInfo() throws Exception {
        String clientKey = "guest-online-form";
        SanPhamChiTiet productDetail = createProductDetail("Giay Guest Form", "40", 10, "2500000");
        createDiscount("GUESTLOGIN", "AMOUNT", "100000", null, "0");

        mockMvc.perform(post("/khach-hang/gio-hang/them")
                        .with(csrf())
                        .param("clientKey", clientKey)
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang?clientKey=" + clientKey));

        GioHang cart = gioHangRepository.findFirstByClientKeyAndTrangThaiIgnoreCase(clientKey, "DANG_SU_DUNG")
                .orElseThrow();
        assertThat(cart.getNguoiDung()).isNull();
        assertThat(cart.getClientKey()).isEqualTo(clientKey);
        assertThat(gioHangChiTietRepository.findByGioHangOrderByIdDesc(cart).get(0).getSoLuong()).isEqualTo(2);
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);

        mockMvc.perform(get("/khach-hang/gio-hang").param("clientKey", clientKey))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/gio-hang"))
                .andExpect(model().attribute("canUseDiscount", false))
                .andExpect(content().string(containsString("Khách vãng lai cần đăng nhập để áp dụng mã giảm giá.")))
                .andExpect(content().string(containsString("Đăng nhập ngay")))
                .andExpect(content().string(not(containsString("name=\"idMaGiamGia\""))))
                .andExpect(content().string(containsString("name=\"tenKhachLe\"")))
                .andExpect(content().string(containsString("name=\"emailKhachLe\"")))
                .andExpect(content().string(containsString("name=\"sdtKhachLe\"")));
    }

    @Test
    void guestCannotCheckoutWithoutNameEmailAndPhone() throws Exception {
        String clientKey = "guest-missing-contact";
        SanPhamChiTiet productDetail = createProductDetail("Giay Guest Missing Contact", "41", 10, "3100000");
        Xa shippingWard = createShippingWard("Ha Noi", "Cau Giay", "Dich Vong");
        GioHang cart = createGuestCart(clientKey);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(csrf())
                        .param("clientKey", clientKey), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang?clientKey=" + clientKey))
                .andExpect(flash().attributeExists("error"));

        assertThat(hoaDonRepository.findByClientKeyKhachLeOrderByIdDesc(clientKey)).isEmpty();
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DANG_SU_DUNG");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);
    }

    @Test
    void guestCannotCheckoutWithDiscountCode() throws Exception {
        String clientKey = "guest-discount-blocked";
        SanPhamChiTiet productDetail = createProductDetail("Giay Guest Discount Blocked", "42", 10, "3100000");
        Xa shippingWard = createShippingWard("Ha Noi", "Cau Giay", "Dich Vong");
        MaGiamGia discount = createDiscount("GUESTNO", "AMOUNT", "200000", null, "0");
        GioHang cart = createGuestCart(clientKey);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(csrf())
                        .param("clientKey", clientKey)
                        .param("tenKhachLe", "Nguyen Van Guest")
                        .param("emailKhachLe", "guest-discount@example.com")
                        .param("sdtKhachLe", "0912345678")
                        .param("idMaGiamGia", discount.getId().toString()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang?clientKey=" + clientKey))
                .andExpect(flash().attribute(
                        "error",
                        "Khách vãng lai cần đăng nhập để áp dụng mã giảm giá."));

        assertThat(hoaDonRepository.findByClientKeyKhachLeOrderByIdDesc(clientKey)).isEmpty();
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DANG_SU_DUNG");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);
    }

    @Test
    void guestCanCheckoutOnlineWithNameEmailAndPhone() throws Exception {
        String clientKey = "guest-checkout-success";
        SanPhamChiTiet productDetail = createProductDetail("Giay Guest Checkout", "42", 10, "3100000");
        Xa shippingWard = createShippingWard("Ha Noi", "Cau Giay", "Dich Vong");
        MaGiamGia discount = createDiscount("GUESTAUTO", "AMOUNT", "500000", null, "0");
        GioHang cart = createGuestCart(clientKey);
        createCartItem(cart, productDetail, 2);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(csrf())
                        .param("clientKey", clientKey)
                        .param("tenKhachLe", "Nguyen Van Guest")
                        .param("emailKhachLe", "Guest@Example.COM")
                        .param("sdtKhachLe", "0912 345 678"), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*?clientKey=" + clientKey));

        HoaDon invoice = hoaDonRepository.findByClientKeyKhachLeOrderByIdDesc(clientKey).get(0);
        assertThat(invoice.getNguoiDung()).isNull();
        assertThat(invoice.getTenKhachLe()).isEqualTo("Nguyen Van Guest");
        assertThat(invoice.getEmailKhachLe()).isEqualTo("guest@example.com");
        assertThat(invoice.getSdtKhachLe()).isEqualTo("0912345678");
        assertThat(invoice.getClientKeyKhachLe()).isEqualTo(clientKey);
        assertThat(invoice.getTrangThaiDon()).isEqualTo("CHO_XAC_NHAN");
        assertThat(invoice.getMaGiamGia()).isNull();
        assertThat(invoice.getTongTien()).isEqualByComparingTo(new BigDecimal("6230000"));
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DA_DAT_HANG");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(10);

        mockMvc.perform(get("/khach-hang/don-hang/{id}", invoice.getId()).param("clientKey", clientKey))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/don-hang-chi-tiet"))
                .andExpect(content().string(containsString("Nguyen Van Guest")))
                .andExpect(content().string(containsString("guest@example.com")))
                .andExpect(content().string(containsString("0912345678")));

        mockMvc.perform(get("/khach-hang/don-hang/{id}", invoice.getId()).param("clientKey", "guest-other"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/don-hang?clientKey=guest-other"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void customerCanCancelWaitingOrConfirmedOrderAndStockReturnsToShop() throws Exception {
        NguoiDung customer = createCustomer("buyer-cancel-order@example.com");
        NguoiDung otherCustomer = createCustomer("buyer-after-cancel@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Customer Cancel", "42", 5, "3100000");
        MaGiamGia discount = createDiscount("CANCELBUY", "AMOUNT", "100000", null, "0");
        HoaDon invoice = createInvoice(customer, "DA_XAC_NHAN", discount);
        createInvoiceDetail(invoice, productDetail, 3);
        productDetail.setSoLuong(2);
        sanPhamChiTietRepository.save(productDetail);
        discount.setSoLuongDaDung(1);
        maGiamGiaRepository.save(discount);

        mockMvc.perform(post("/khach-hang/don-hang/{id}/huy", invoice.getId())
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/don-hang/" + invoice.getId()));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("HUY");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(5);
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();

        mockMvc.perform(post("/khach-hang/gio-hang/them")
                        .with(customerAuth(otherCustomer))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"));
    }

    @Test
    void customerCannotCancelShippingOrder() throws Exception {
        NguoiDung customer = createCustomer("buyer-cannot-cancel-shipping@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Shipping Cancel", "43", 5, "3100000");
        HoaDon invoice = createInvoice(customer, "DANG_GIAO", null);
        createInvoiceDetail(invoice, productDetail, 2);
        productDetail.setSoLuong(3);
        sanPhamChiTietRepository.save(productDetail);

        mockMvc.perform(post("/khach-hang/don-hang/{id}/huy", invoice.getId())
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/don-hang/" + invoice.getId()))
                .andExpect(flash().attribute(
                        "error",
                        "Chỉ được hủy đơn khi đơn đang chờ xác nhận hoặc đã xác nhận. Đơn đang giao hoặc đã giao không thể hủy."));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("DANG_GIAO");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(3);
    }

    @Test
    void customerCanConfirmReceivedShippingOrder() throws Exception {
        NguoiDung customer = createCustomer("buyer-confirm-received@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Confirm Received", "43", 5, "3100000");
        HoaDon invoice = createInvoice(customer, "DANG_GIAO", null);
        createInvoiceDetail(invoice, productDetail, 2);
        productDetail.setSoLuong(3);
        sanPhamChiTietRepository.save(productDetail);

        mockMvc.perform(get("/khach-hang/don-hang/{id}", invoice.getId()).with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đã nhận hàng")));

        mockMvc.perform(post("/khach-hang/don-hang/{id}/da-nhan", invoice.getId())
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/don-hang/" + invoice.getId()));

        HoaDon updated = hoaDonRepository.findById(invoice.getId()).orElseThrow();
        assertThat(updated.getTrangThaiDon()).isEqualTo("HOAN_THANH");
        assertThat(updated.getTrangThaiThanhToan()).isEqualTo(ThanhToanOptions.PAID);
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(3);
    }

    @Test
    void customerCanReturnCompletedOrderAndStockReturnsToShop() throws Exception {
        NguoiDung customer = createCustomer("buyer-return-order@example.com");
        NguoiDung otherCustomer = createCustomer("buyer-after-return@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Customer Return", "44", 6, "3200000");
        HoaDon invoice = createInvoice(customer, "HOAN_THANH", null);
        createInvoiceDetail(invoice, productDetail, 4);
        productDetail.setSoLuong(2);
        sanPhamChiTietRepository.save(productDetail);

        mockMvc.perform(post("/khach-hang/don-hang/{id}/hoan-tra", invoice.getId())
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/don-hang/" + invoice.getId()))
                .andExpect(flash().attribute("success", "Yêu cầu hoàn hàng đã được ghi nhận. Vui lòng chờ 2-3 ngày để nhận lại tiền."));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("HOAN_TRA");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(6);

        mockMvc.perform(post("/khach-hang/gio-hang/them")
                        .with(customerAuth(otherCustomer))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "6"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"));
    }

    @Test
    void customerCannotCheckoutWithoutShippingAddress() throws Exception {
        NguoiDung customer = createCustomer("buyer-missing-shipping@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Missing Shipping", "46", 10, "3100000");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 1);

        mockMvc.perform(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"))
                .andExpect(flash().attribute("error", "Vui lòng chọn tỉnh/thành phố giao hàng."));

        assertThat(hoaDonRepository.findByNguoiDungOrderByIdDesc(customer)).isEmpty();
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DANG_SU_DUNG");
    }

    @Test
    void onlineCheckoutSucceedsWhenOfflineSaleRunsStockOut() throws Exception {
        NguoiDung customer = createCustomer("buyer-backorder@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Backorder", "42", 1, "2700000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 100);

        productDetail.setSoLuong(0);
        sanPhamChiTietRepository.save(productDetail);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"))
                .andExpect(flash().attribute("backorderNotice", containsString("2-3 ngày")));

        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        assertThat(invoice.getTrangThaiDon()).isEqualTo("CHO_XAC_NHAN");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(0);
        assertThat(gioHangRepository.findById(cart.getId()).orElseThrow().getTrangThai()).isEqualTo("DA_DAT_HANG");

        mockMvc.perform(get("/khach-hang/don-hang/{id}", invoice.getId()).with(customerAuth(customer)))
                .andExpect(status().isOk())
                .andExpect(view().name("khach-hang/don-hang-chi-tiet"))
                .andExpect(content().string(containsString("2-3 ngày")));
        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DA_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("DA_XAC_NHAN");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(-100);
    }

    @Test
    void customerCannotOrderMoreThanMinusOneHundredBackorderLimit() throws Exception {
        NguoiDung customer = createCustomer("buyer-backorder-limit@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Backorder Limit", "42", 0, "2700000");

        mockMvc.perform(post("/khach-hang/gio-hang/them")
                        .with(customerAuth(customer))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "101"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang"))
                .andExpect(flash().attribute(
                        "error",
                        "Số lượng đặt online không được làm tồn kho âm quá 100 sản phẩm."));

        assertThat(gioHangRepository.findFirstByNguoiDungAndTrangThaiIgnoreCase(customer, "DANG_SU_DUNG"))
                .isEmpty();
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isZero();
    }

    @Test
    void adminCannotConfirmOnlineOrderWhenStockWouldGoBelowMinusOneHundred() throws Exception {
        NguoiDung customer = createCustomer("buyer-confirm-backorder-limit@example.com");
        SanPhamChiTiet productDetail = createProductDetail("Giay Confirm Backorder Limit", "42", 0, "2700000");
        Xa shippingWard = createShippingWard("Hà Nội", "Cầu Giấy", "Dịch Vọng");
        GioHang cart = createCart(customer);
        createCartItem(cart, productDetail, 100);

        mockMvc.perform(withShippingAddress(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()), shippingWard))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/khach-hang/don-hang/*"));

        HoaDon invoice = hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).get(0);
        productDetail.setSoLuong(-1);
        sanPhamChiTietRepository.save(productDetail);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DA_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/sua"))
                .andExpect(flash().attribute(
                        "error",
                        "Tồn kho sau khi xác nhận không được âm quá 100 sản phẩm."));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("CHO_XAC_NHAN");
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(-1);
    }

    @Test
    void customerCannotCheckoutEmptyCart() throws Exception {
        NguoiDung customer = createCustomer("buyer-empty-cart@example.com");

        mockMvc.perform(post("/khach-hang/dat-hang")
                        .with(customerAuth(customer))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/khach-hang/gio-hang"))
                .andExpect(flash().attribute("error", "Giỏ hàng đang trống, chưa thể đặt hàng."));

        assertThat(hoaDonRepository.findByNguoiDungOrderByIdDesc(customer)).isEmpty();
    }

    private RequestPostProcessor customerAuth(NguoiDung customer) {
        SneakerUserDetails userDetails = new SneakerUserDetails(customer);
        return authentication(new UsernamePasswordAuthenticationToken(
                userDetails,
                userDetails.getPassword(),
                userDetails.getAuthorities()));
    }

    private MockHttpServletRequestBuilder withShippingAddress(MockHttpServletRequestBuilder request, Xa xa) {
        return withShippingAddress(request, xa, "Số 1 Trần Thái Tông");
    }

    private MockHttpServletRequestBuilder withShippingAddress(
            MockHttpServletRequestBuilder request,
            Xa xa,
            String diaChiGiaoHang) {
        Huyen huyen = xa.getHuyen();
        Tinh tinh = huyen.getTinh();
        return request
                .param("idTinh", tinh.getId().toString())
                .param("idHuyen", huyen.getId().toString())
                .param("idXa", xa.getId().toString())
                .param("diaChiGiaoHang", diaChiGiaoHang);
    }

    private NguoiDung createCustomer(String email) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG"));
        nguoiDung.setHoTen("Khách Hàng Mua Hàng");
        nguoiDung.setEmail(email);
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(true);
        return nguoiDungRepository.save(nguoiDung);
    }

    private GioHang createCart(NguoiDung customer) {
        GioHang gioHang = new GioHang();
        gioHang.setNguoiDung(customer);
        gioHang.setTrangThai("DANG_SU_DUNG");
        return gioHangRepository.save(gioHang);
    }

    private GioHang createGuestCart(String clientKey) {
        GioHang gioHang = new GioHang();
        gioHang.setClientKey(clientKey);
        gioHang.setTrangThai("DANG_SU_DUNG");
        return gioHangRepository.save(gioHang);
    }

    private GioHangChiTiet createCartItem(GioHang cart, SanPhamChiTiet productDetail, int quantity) {
        GioHangChiTiet item = new GioHangChiTiet();
        item.setGioHang(cart);
        item.setSanPhamChiTiet(productDetail);
        item.setSoLuong(quantity);
        GioHangChiTiet savedItem = gioHangChiTietRepository.save(item);
        return savedItem;
    }

    private Xa createShippingWard(String provinceName, String districtName, String wardName) {
        Tinh tinh = new Tinh();
        tinh.setTenTinh(provinceName);
        tinh.setTrangThai(true);
        Tinh savedTinh = tinhRepository.save(tinh);

        Huyen huyen = new Huyen();
        huyen.setTinh(savedTinh);
        huyen.setTenHuyen(districtName);
        huyen.setTrangThai(true);
        Huyen savedHuyen = huyenRepository.save(huyen);

        Xa xa = new Xa();
        xa.setHuyen(savedHuyen);
        xa.setTenXa(wardName);
        xa.setTrangThai(true);
        return xaRepository.save(xa);
    }

    private HoaDon createInvoice(NguoiDung customer, String status, MaGiamGia discount) {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setNguoiDung(customer);
        hoaDon.setMaGiamGia(discount);
        hoaDon.setTrangThaiDon(status);
        hoaDon.setTongTien(BigDecimal.ZERO);
        return hoaDonRepository.save(hoaDon);
    }

    private HoaDonChiTiet createInvoiceDetail(HoaDon invoice, SanPhamChiTiet productDetail, int quantity) {
        HoaDonChiTiet item = new HoaDonChiTiet();
        item.setHoaDon(invoice);
        item.setSanPhamChiTiet(productDetail);
        item.setSoLuong(quantity);
        item.setGia(productDetail.getGiaBan());
        return hoaDonChiTietRepository.save(item);
    }

    private MaGiamGia createDiscount(
            String code,
            String type,
            String value,
            String maxValue,
            String minimumValue) {
        MaGiamGia discount = new MaGiamGia();
        discount.setMaCode(code);
        discount.setKieuGiamGia(type);
        discount.setGiaTriGiam(new BigDecimal(value));
        discount.setGiaTriGiamToiDa(maxValue == null ? null : new BigDecimal(maxValue));
        discount.setGiaTriToiThieu(minimumValue == null ? null : new BigDecimal(minimumValue));
        discount.setSoLuong(100);
        discount.setSoLuongDaDung(0);
        discount.setNgayBatDau(LocalDateTime.now().minusDays(1));
        discount.setNgayKetThuc(LocalDateTime.now().plusDays(7));
        discount.setTrangThai(true);
        return maGiamGiaRepository.save(discount);
    }

    private SanPhamChiTiet createProductDetail(String productName, String sizeName, int stock, String price) {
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
        sanPhamChiTiet.setGiaBan(new BigDecimal(price));
        sanPhamChiTiet.setTrangThai(true);
        return sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    private SanPham createProductWithoutVariant(String productName, String categoryName, String price) {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setTenDanhMuc(categoryName);
        danhMuc.setTrangThai(true);
        DanhMuc savedDanhMuc = danhMucRepository.save(danhMuc);

        SanPham sanPham = new SanPham();
        sanPham.setDanhMuc(savedDanhMuc);
        sanPham.setTenSanPham(productName);
        sanPham.setGiaGoc(new BigDecimal(price));
        sanPham.setTrangThai(true);
        return sanPhamRepository.save(sanPham);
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
        hoaDonChiTietRepository.deleteAll();
        gioHangChiTietRepository.deleteAll();
        hoaDonRepository.deleteAll();
        gioHangRepository.deleteAll();
        diaChiVanChuyenRepository.deleteAll();
        maGiamGiaRepository.deleteAll();
        hinhAnhSanPhamRepository.deleteAll();
        sanPhamChiTietRepository.deleteAll();
        sanPhamRepository.deleteAll();
        danhMucRepository.deleteAll();
        kichThuocRepository.deleteAll();
        mauSacRepository.deleteAll();
        kieuDangRepository.deleteAll();
        xaRepository.deleteAll();
        huyenRepository.deleteAll();
        tinhRepository.deleteAll();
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
}
