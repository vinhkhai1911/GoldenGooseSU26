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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.example.datn_su26.entity.DanhMuc;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.KichThuoc;
import com.example.datn_su26.entity.KieuDang;
import com.example.datn_su26.entity.MaGiamGia;
import com.example.datn_su26.entity.MauSac;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPham;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.DanhMucRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.KichThuocRepository;
import com.example.datn_su26.repository.KieuDangRepository;
import com.example.datn_su26.repository.MaGiamGiaRepository;
import com.example.datn_su26.repository.MauSacRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamRepository;
import com.example.datn_su26.repository.VaiTroRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class BanHangTaiQuayTests {

    private static final String CUSTOMER_EMAIL = "offline-customer@test.example";
    private static final String PRODUCT_NAME = "POS Sneaker Test";
    private static final String CATEGORY_NAME = "POS Category Test";
    private static final String SIZE_NAME = "POS-42";
    private static final String COLOR_NAME = "POS White";
    private static final String STYLE_NAME = "POS Low";
    private static final String DISCOUNT_CODE = "POSSALE";
    private static final String SMALL_DISCOUNT_CODE = "POSSMALL";
    private static final String BEST_DISCOUNT_CODE = "POSBEST";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private KichThuocRepository kichThuocRepository;

    @Autowired
    private MauSacRepository mauSacRepository;

    @Autowired
    private KieuDangRepository kieuDangRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private MaGiamGiaRepository maGiamGiaRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private HoaDonChiTietRepository hoaDonChiTietRepository;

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
    void staffCanOpenOfflineSalePage() throws Exception {
        mockMvc.perform(get("/nhan-vien/ban-hang-tai-quay")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("nhan-vien/ban-hang-tai-quay/index"));
    }

    @Test
    void adminCanOpenOfflineSalePageLikeStaff() throws Exception {
        mockMvc.perform(get("/nhan-vien/ban-hang-tai-quay")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("nhan-vien/ban-hang-tai-quay/index"));
    }

    @Test
    void counterSalePageOnlySupportsInStorePickup() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Integer invoiceId = extractInvoiceId(createResult.getResponse().getRedirectedUrl());

        mockMvc.perform(get("/nhan-vien/ban-hang-tai-quay")
                        .param("hoaDonId", invoiceId.toString())
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("khách nhận hàng trực tiếp tại cửa hàng")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("counterDeliveryToggle"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("counterShippingFeePreview"))));
    }

    @Test
    void staffCanCompleteOfflineSaleAndDecreaseStock() throws Exception {
        NguoiDung customer = createCustomer();
        SanPhamChiTiet productDetail = createProductDetail(10, "3000000");
        MaGiamGia discount = createFixedDiscount();

        MvcResult createResult = mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("idMaGiamGia", discount.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Integer invoiceId = extractInvoiceId(createResult.getResponse().getRedirectedUrl());

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/them-san-pham", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        HoaDon invoiceBeforeCheckout = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(invoiceBeforeCheckout.getTongTien()).isEqualByComparingTo(new BigDecimal("5500000.00"));

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/thanh-toan", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        HoaDon completedInvoice = hoaDonRepository.findById(invoiceId).orElseThrow();
        SanPhamChiTiet updatedProductDetail = sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow();
        MaGiamGia updatedDiscount = maGiamGiaRepository.findById(discount.getId()).orElseThrow();

        assertThat(completedInvoice.getTrangThaiDon()).isEqualTo("HOAN_THANH");
        assertThat(completedInvoice.getPhuongThucThanhToan()).isEqualTo(ThanhToanOptions.CASH);
        assertThat(completedInvoice.getTrangThaiThanhToan()).isEqualTo(ThanhToanOptions.PAID);
        assertThat(completedInvoice.getMaThanhToan()).isEqualTo("GG" + invoiceId + "-" + ThanhToanOptions.CASH);
        assertThat(completedInvoice.getTongTien()).isEqualByComparingTo(new BigDecimal("5500000.00"));
        assertThat(updatedProductDetail.getSoLuong()).isEqualTo(8);
        assertThat(updatedDiscount.getSoLuongDaDung()).isEqualTo(1);
    }

    @Test
    void staffCanCompleteOfflineSaleWithQrPayment() throws Exception {
        NguoiDung customer = createCustomer();
        SanPhamChiTiet productDetail = createProductDetail(10, "3000000");

        MvcResult createResult = mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Integer invoiceId = extractInvoiceId(createResult.getResponse().getRedirectedUrl());

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/them-san-pham", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/thanh-toan", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("phuongThucThanhToan", ThanhToanOptions.QR_CODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        HoaDon completedInvoice = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(completedInvoice.getTrangThaiDon()).isEqualTo("HOAN_THANH");
        assertThat(completedInvoice.getPhuongThucThanhToan()).isEqualTo(ThanhToanOptions.QR_CODE);
        assertThat(completedInvoice.getTrangThaiThanhToan()).isEqualTo(ThanhToanOptions.PAID);
        assertThat(completedInvoice.getMaThanhToan()).isEqualTo("GG" + invoiceId + "-" + ThanhToanOptions.QR_CODE);
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(9);
    }

    @Test
    void staffOfflineSaleUsesSelectedDiscountCode() throws Exception {
        NguoiDung customer = createCustomer();
        SanPhamChiTiet productDetail = createProductDetail(10, "3000000");
        MaGiamGia smallerDiscount = createFixedDiscount(SMALL_DISCOUNT_CODE, "300000");
        MaGiamGia betterDiscount = createFixedDiscount(BEST_DISCOUNT_CODE, "700000");

        MvcResult createResult = mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("idMaGiamGia", betterDiscount.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Integer invoiceId = extractInvoiceId(createResult.getResponse().getRedirectedUrl());

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/them-san-pham", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        HoaDon invoice = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(invoice.getMaGiamGia().getId()).isEqualTo(betterDiscount.getId());
        assertThat(invoice.getTongTien()).isEqualByComparingTo(new BigDecimal("5300000.00"));
        assertThat(maGiamGiaRepository.findById(smallerDiscount.getId()).orElseThrow().getSoLuongDaDung()).isZero();

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/thanh-toan", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        assertThat(maGiamGiaRepository.findById(betterDiscount.getId()).orElseThrow().getSoLuongDaDung()).isEqualTo(1);
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(8);
    }

    @Test
    void counterSaleAutomaticallyUsesBestDiscountAndKeepsManualChoice() throws Exception {
        NguoiDung customer = createCustomer();
        SanPhamChiTiet productDetail = createProductDetail(10, "3000000");
        MaGiamGia smallerDiscount = createFixedDiscount(SMALL_DISCOUNT_CODE, "300000");
        MaGiamGia betterDiscount = createFixedDiscount(BEST_DISCOUNT_CODE, "700000");

        MvcResult createResult = mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Integer invoiceId = extractInvoiceId(createResult.getResponse().getRedirectedUrl());

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/them-san-pham", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection());

        HoaDon automaticallyDiscounted = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(automaticallyDiscounted.getMaGiamGia().getId()).isEqualTo(betterDiscount.getId());
        assertThat(automaticallyDiscounted.isTuDongChonMaGiamGia()).isTrue();

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/thong-tin", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("idMaGiamGia", smallerDiscount.getId().toString())
                        .param("discountSelectionManuallyChanged", "true"))
                .andExpect(status().is3xxRedirection());

        HoaDon manuallyDiscounted = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(manuallyDiscounted.getMaGiamGia().getId()).isEqualTo(smallerDiscount.getId());
        assertThat(manuallyDiscounted.isTuDongChonMaGiamGia()).isFalse();

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/them-san-pham", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "1"))
                .andExpect(status().is3xxRedirection());

        assertThat(hoaDonRepository.findById(invoiceId).orElseThrow().getMaGiamGia().getId())
                .isEqualTo(smallerDiscount.getId());
    }

    @Test
    void walkInCustomerCannotUseDiscountCodeAtCounter() throws Exception {
        SanPhamChiTiet productDetail = createProductDetail(10, "3000000");
        MaGiamGia discount = createFixedDiscount();

        MvcResult createResult = mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Integer invoiceId = extractInvoiceId(createResult.getResponse().getRedirectedUrl());

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/them-san-pham", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        HoaDon invoiceBeforeCheckout = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(invoiceBeforeCheckout.getNguoiDung()).isNull();
        assertThat(invoiceBeforeCheckout.getMaGiamGia()).isNull();
        assertThat(invoiceBeforeCheckout.getTongTien()).isEqualByComparingTo(new BigDecimal("6000000.00"));

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/thanh-toan", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId));

        HoaDon completedInvoice = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(completedInvoice.getMaGiamGia()).isNull();
        assertThat(completedInvoice.getTongTien()).isEqualByComparingTo(new BigDecimal("6000000.00"));
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(8);
    }

    @Test
    void staffCannotCreateMoreThanFivePendingCounterInvoices() throws Exception {
        for (int index = 0; index < 5; index++) {
            mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                            .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                            .with(csrf()))
                    .andExpect(status().is3xxRedirection());
        }

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay"))
                .andExpect(flash().attribute("error", "Chỉ được tạo tối đa 5 hóa đơn chờ tại quầy."));

        assertThat(hoaDonRepository.countPendingCounterInvoices("CHO_XAC_NHAN")).isEqualTo(5);
    }

    @Test
    void staffCannotManuallyAttachDiscountToWalkInInvoice() throws Exception {
        MaGiamGia discount = createFixedDiscount();

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idMaGiamGia", discount.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay"))
                .andExpect(flash().attribute(
                        "error",
                        "Khách lẻ không được áp dụng mã giảm giá khi mua tại cửa hàng."));

        assertThat(hoaDonRepository.findAll()).isEmpty();
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
    }

    @Test
    void staffCannotSellMoreThanStock() throws Exception {
        NguoiDung customer = createCustomer();
        SanPhamChiTiet productDetail = createProductDetail(1, "3000000");

        MvcResult createResult = mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/hoa-don")
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Integer invoiceId = extractInvoiceId(createResult.getResponse().getRedirectedUrl());

        mockMvc.perform(post("/nhan-vien/ban-hang-tai-quay/{id}/them-san-pham", invoiceId)
                        .with(user("nhanvien@beesport.com").roles("NHAN_VIEN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/nhan-vien/ban-hang-tai-quay?hoaDonId=" + invoiceId))
                .andExpect(flash().attribute("error", "Số lượng bán không được vượt quá tồn kho."));

        HoaDon invoice = hoaDonRepository.findById(invoiceId).orElseThrow();
        assertThat(hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(invoice)).isEmpty();
        assertThat(sanPhamChiTietRepository.findById(productDetail.getId()).orElseThrow().getSoLuong()).isEqualTo(1);
    }

    private Integer extractInvoiceId(String redirectedUrl) {
        String marker = "hoaDonId=";
        return Integer.valueOf(redirectedUrl.substring(redirectedUrl.indexOf(marker) + marker.length()));
    }

    private NguoiDung createCustomer() {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG"));
        nguoiDung.setHoTen("Offline Customer");
        nguoiDung.setEmail(CUSTOMER_EMAIL);
        nguoiDung.setSoDienThoai("0912345678");
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(true);
        return nguoiDungRepository.save(nguoiDung);
    }

    private SanPhamChiTiet createProductDetail(int stock, String price) {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setTenDanhMuc(CATEGORY_NAME);
        danhMuc.setTrangThai(true);
        danhMuc = danhMucRepository.save(danhMuc);

        SanPham sanPham = new SanPham();
        sanPham.setDanhMuc(danhMuc);
        sanPham.setTenSanPham(PRODUCT_NAME);
        sanPham.setGiaGoc(new BigDecimal("1000000"));
        sanPham.setTrangThai(true);
        sanPham = sanPhamRepository.save(sanPham);

        KichThuoc kichThuoc = new KichThuoc();
        kichThuoc.setTenKichThuoc(SIZE_NAME);
        kichThuoc.setTrangThai(true);
        kichThuoc = kichThuocRepository.save(kichThuoc);

        MauSac mauSac = new MauSac();
        mauSac.setTenMau(COLOR_NAME);
        mauSac.setTrangThai(true);
        mauSac = mauSacRepository.save(mauSac);

        KieuDang kieuDang = new KieuDang();
        kieuDang.setTenKieuDang(STYLE_NAME);
        kieuDang.setTrangThai(true);
        kieuDang = kieuDangRepository.save(kieuDang);

        SanPhamChiTiet sanPhamChiTiet = new SanPhamChiTiet();
        sanPhamChiTiet.setSanPham(sanPham);
        sanPhamChiTiet.setKichThuoc(kichThuoc);
        sanPhamChiTiet.setMauSac(mauSac);
        sanPhamChiTiet.setKieuDang(kieuDang);
        sanPhamChiTiet.setSoLuong(stock);
        sanPhamChiTiet.setGiaBan(new BigDecimal(price));
        sanPhamChiTiet.setTrangThai(true);
        return sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    private MaGiamGia createFixedDiscount() {
        return createFixedDiscount(DISCOUNT_CODE, "500000");
    }

    private MaGiamGia createFixedDiscount(String code, String amount) {
        MaGiamGia maGiamGia = new MaGiamGia();
        maGiamGia.setMaCode(code);
        maGiamGia.setKieuGiamGia("AMOUNT");
        maGiamGia.setGiaTriGiam(new BigDecimal(amount));
        maGiamGia.setGiaTriToiThieu(BigDecimal.ZERO);
        maGiamGia.setSoLuong(5);
        maGiamGia.setSoLuongDaDung(0);
        maGiamGia.setNgayBatDau(LocalDateTime.now().minusDays(1));
        maGiamGia.setNgayKetThuc(LocalDateTime.now().plusDays(1));
        maGiamGia.setTrangThai(true);
        return maGiamGiaRepository.save(maGiamGia);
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
        hoaDonRepository.findAll().forEach(hoaDon -> {
            hoaDonChiTietRepository.deleteAll(hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
            hoaDonRepository.delete(hoaDon);
        });

        nguoiDungRepository.findByEmailIgnoreCase(CUSTOMER_EMAIL).ifPresent(customer -> {
            hoaDonRepository.findByNguoiDungOrderByIdDesc(customer).forEach(hoaDon -> {
                hoaDonChiTietRepository.deleteAll(hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
                hoaDonRepository.delete(hoaDon);
            });
            nguoiDungRepository.delete(customer);
        });

        sanPhamRepository.findAll().stream()
                .filter(sanPham -> PRODUCT_NAME.equals(sanPham.getTenSanPham()))
                .forEach(sanPham -> {
                    sanPhamChiTietRepository.findAllByOrderByIdDesc().stream()
                            .filter(sanPhamChiTiet -> sanPhamChiTiet.getSanPham() != null
                                    && sanPham.getId().equals(sanPhamChiTiet.getSanPham().getId()))
                            .forEach(sanPhamChiTietRepository::delete);
                    sanPhamRepository.delete(sanPham);
                });

        danhMucRepository.findAll().stream()
                .filter(danhMuc -> CATEGORY_NAME.equals(danhMuc.getTenDanhMuc()))
                .forEach(danhMucRepository::delete);
        kichThuocRepository.findAll().stream()
                .filter(kichThuoc -> SIZE_NAME.equals(kichThuoc.getTenKichThuoc()))
                .forEach(kichThuocRepository::delete);
        mauSacRepository.findAll().stream()
                .filter(mauSac -> COLOR_NAME.equals(mauSac.getTenMau()))
                .forEach(mauSacRepository::delete);
        kieuDangRepository.findAll().stream()
                .filter(kieuDang -> STYLE_NAME.equals(kieuDang.getTenKieuDang()))
                .forEach(kieuDangRepository::delete);
        maGiamGiaRepository.findAll().stream()
                .filter(maGiamGia -> DISCOUNT_CODE.equals(maGiamGia.getMaCode())
                        || SMALL_DISCOUNT_CODE.equals(maGiamGia.getMaCode())
                        || BEST_DISCOUNT_CODE.equals(maGiamGia.getMaCode()))
                .forEach(maGiamGiaRepository::delete);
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
