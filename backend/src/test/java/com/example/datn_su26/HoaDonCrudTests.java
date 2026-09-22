package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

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
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.util.HoaDonTypeOptions;
import com.example.datn_su26.util.ThanhToanOptions;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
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
class HoaDonCrudTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private HoaDonChiTietRepository hoaDonChiTietRepository;

    @Autowired
    private MaGiamGiaRepository maGiamGiaRepository;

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
    void adminCanCreateUpdateAndDeleteInvoice() throws Exception {
        NguoiDung customer = createCustomer("invoice-customer@example.com", true);

        mockMvc.perform(post("/admin/hoa-don/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("trangThaiDon", "CHO_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        HoaDon created = hoaDonRepository.findAll().get(0);
        assertThat(created.getNguoiDung().getId()).isEqualTo(customer.getId());
        assertThat(created.getTrangThaiDon()).isEqualTo("CHO_XAC_NHAN");
        assertThat(created.getMaGiamGia()).isNull();
        assertThat(created.getTongTien()).isEqualByComparingTo(BigDecimal.ZERO);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("trangThaiDon", "DANG_GIAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(hoaDonRepository.findById(created.getId()).orElseThrow().getTrangThaiDon())
                .isEqualTo("DANG_GIAO");

        mockMvc.perform(post("/admin/hoa-don/{id}/xoa", created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(hoaDonRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminUpdateInvoiceOnlyChangesOrderStatus() throws Exception {
        NguoiDung originalCustomer = createCustomer("status-only-original@example.com", true);
        NguoiDung submittedCustomer = createCustomer("status-only-submitted@example.com", true);
        MaGiamGia originalDiscount = createDiscount("STATUSOLD", "FIXED", "100000", null, "0");
        MaGiamGia submittedDiscount = createDiscount("STATUSNEW", "FIXED", "200000", null, "0");
        HoaDon invoice = createInvoice(originalCustomer, "CHO_XAC_NHAN");
        invoice.setMaGiamGia(originalDiscount);
        hoaDonRepository.save(invoice);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", submittedCustomer.getId().toString())
                        .param("idMaGiamGia", submittedDiscount.getId().toString())
                        .param("trangThaiDon", "DANG_GIAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        HoaDon updated = hoaDonRepository.findById(invoice.getId()).orElseThrow();
        assertThat(updated.getTrangThaiDon()).isEqualTo("DANG_GIAO");
        assertThat(updated.getNguoiDung().getId()).isEqualTo(originalCustomer.getId());
        assertThat(updated.getMaGiamGia().getId()).isEqualTo(originalDiscount.getId());
    }

    @Test
    void adminCannotMarkOrderCompletedFromManagementForm() throws Exception {
        NguoiDung customer = createCustomer("admin-cannot-complete@example.com", true);
        HoaDon invoice = createInvoice(customer, "DANG_GIAO");

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "HOAN_THANH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/sua"))
                .andExpect(flash().attribute("error", "Trạng thái hóa đơn không hợp lệ."));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon())
                .isEqualTo("DANG_GIAO");
    }

    @Test
    void adminCannotChangeStatusAfterCustomerConfirmedReceived() throws Exception {
        NguoiDung customer = createCustomer("admin-cannot-edit-completed@example.com", true);
        HoaDon invoice = createInvoice(customer, "HOAN_THANH");
        String errorMessage = "Đơn hàng đã hoàn thành sau khi khách xác nhận nhận hàng, admin không thể sửa trạng thái nữa.";

        mockMvc.perform(get("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"))
                .andExpect(flash().attribute("error", errorMessage));

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DANG_GIAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"))
                .andExpect(flash().attribute("error", errorMessage));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon())
                .isEqualTo("HOAN_THANH");

        mockMvc.perform(get("/admin/hoa-don/{id}/chi-tiet", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/chi-tiet/index"))
                .andExpect(model().attribute("canUpdateStatus", false));

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/trang-thai", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "HUY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"))
                .andExpect(flash().attribute("error", errorMessage));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon())
                .isEqualTo("HOAN_THANH");
    }

    @Test
    void adminCanUpdateOrderStatusFromInvoiceDetailPage() throws Exception {
        NguoiDung customer = createCustomer("detail-status@example.com", true);
        HoaDon invoice = createInvoice(customer, "DA_XAC_NHAN");

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/trang-thai", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DANG_GIAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon())
                .isEqualTo("DANG_GIAO");

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/trang-thai", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "HOAN_THANH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"))
                .andExpect(flash().attribute("error", "Trạng thái hóa đơn không hợp lệ."));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon())
                .isEqualTo("DANG_GIAO");

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/trang-thai", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "SAI_TRANG_THAI"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"))
                .andExpect(flash().attribute("error", "Trạng thái hóa đơn không hợp lệ."));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon())
                .isEqualTo("DANG_GIAO");
    }

    @Test
    void adminConfirmInvoiceDeductsProductStockOnce() throws Exception {
        NguoiDung customer = createCustomer("confirm-stock@example.com", true);
        ProductDetailData productDetail = createProductDetail("Giay Confirm Stock", "42", 4, "2500000");
        HoaDon invoice = createInvoice(customer, "CHO_XAC_NHAN");
        createInvoiceDetail(invoice, productDetail.sanPhamChiTiet(), 3);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DA_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        HoaDon confirmedInvoice = hoaDonRepository.findById(invoice.getId()).orElseThrow();
        assertThat(confirmedInvoice.getTrangThaiDon()).isEqualTo("DA_XAC_NHAN");
        assertThat(confirmedInvoice.getTrangThaiThanhToan()).isEqualTo(ThanhToanOptions.PAID);
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(1);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DANG_GIAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("DANG_GIAO");
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(1);
    }

    @Test
    void adminCannotShipOnlineInvoiceUntilBackorderStockIsReplenished() throws Exception {
        NguoiDung customer = createCustomer("ship-backorder@example.com", true);
        ProductDetailData productDetail = createProductDetail("Giay Backorder Ship", "42", 2, "2500000");
        HoaDon invoice = createInvoice(customer, "CHO_XAC_NHAN");
        invoice.setDiaChiGiaoHang("Số 1 phố kiểm thử");
        hoaDonRepository.save(invoice);
        createInvoiceDetail(invoice, productDetail.sanPhamChiTiet(), 5);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DA_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("DA_XAC_NHAN");
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(-3);

        mockMvc.perform(get("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/form"))
                .andExpect(model().attribute("canShipOrder", false))
                .andExpect(model().attribute("shippingBlockedMessage", HoaDonStatusService.SHIPPING_STOCK_BLOCK_MESSAGE));

        mockMvc.perform(get("/admin/hoa-don/{id}/chi-tiet", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/chi-tiet/index"))
                .andExpect(model().attribute("canShipOrder", false))
                .andExpect(model().attribute("shippingBlockedMessage", HoaDonStatusService.SHIPPING_STOCK_BLOCK_MESSAGE));

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/trang-thai", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DANG_GIAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"))
                .andExpect(flash().attribute("error", HoaDonStatusService.SHIPPING_STOCK_BLOCK_MESSAGE));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("DA_XAC_NHAN");

        SanPhamChiTiet replenishedProductDetail = sanPhamChiTietRepository
                .findById(productDetail.sanPhamChiTiet().getId())
                .orElseThrow();
        replenishedProductDetail.setSoLuong(0);
        sanPhamChiTietRepository.save(replenishedProductDetail);

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/trang-thai", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DANG_GIAO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("DANG_GIAO");
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isZero();
    }

    @Test
    void adminCancelWaitingInvoiceDoesNotRestoreProductStockButRestoresDiscountUsageOnce() throws Exception {
        NguoiDung customer = createCustomer("cancel-stock@example.com", true);
        MaGiamGia discount = createDiscount("CANCELSTOCK", "AMOUNT", "100000", null, "0");
        ProductDetailData productDetail = createProductDetail("Giay Cancel Stock", "42", 4, "2500000");
        HoaDon invoice = createInvoice(customer, "CHO_XAC_NHAN");
        invoice.setMaGiamGia(discount);
        hoaDonRepository.save(invoice);
        createInvoiceDetail(invoice, productDetail.sanPhamChiTiet(), 3);

        discount.setSoLuongDaDung(1);
        maGiamGiaRepository.save(discount);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "HUY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("HUY");
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(4);
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "HUY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(4);

        mockMvc.perform(post("/admin/hoa-don/{id}/sua", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "DA_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/sua"))
                .andExpect(flash().attribute("error", "Đơn hàng đã hủy hoặc hoàn trả không thể chuyển sang trạng thái khác."));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("HUY");
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(4);
    }

    @Test
    void adminCancelInvoiceFromDetailPageRestoresProductStock() throws Exception {
        NguoiDung customer = createCustomer("detail-cancel-stock@example.com", true);
        ProductDetailData productDetail = createProductDetail("Giay Detail Cancel", "43", 6, "2700000");
        HoaDon invoice = createInvoice(customer, "DA_XAC_NHAN");
        createInvoiceDetail(invoice, productDetail.sanPhamChiTiet(), 2);

        productDetail.sanPhamChiTiet().setSoLuong(4);
        sanPhamChiTietRepository.save(productDetail.sanPhamChiTiet());

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/trang-thai", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("trangThaiDon", "HUY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTrangThaiDon()).isEqualTo("HUY");
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(6);
    }

    @Test
    void adminDeleteInvoiceRestoresProductStockAndDiscountUsage() throws Exception {
        NguoiDung customer = createCustomer("delete-stock@example.com", true);
        MaGiamGia discount = createDiscount("DELETESTOCK", "AMOUNT", "100000", null, "0");
        ProductDetailData productDetail = createProductDetail("Giay Delete Stock", "44", 5, "2800000");
        HoaDon invoice = createInvoice(customer, "DA_XAC_NHAN");
        invoice.setMaGiamGia(discount);
        hoaDonRepository.save(invoice);
        createInvoiceDetail(invoice, productDetail.sanPhamChiTiet(), 3);

        productDetail.sanPhamChiTiet().setSoLuong(2);
        sanPhamChiTietRepository.save(productDetail.sanPhamChiTiet());
        discount.setSoLuongDaDung(1);
        maGiamGiaRepository.save(discount);

        mockMvc.perform(post("/admin/hoa-don/{id}/xoa", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        assertThat(hoaDonRepository.findById(invoice.getId())).isEmpty();
        assertThat(hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(invoice)).isEmpty();
        assertThat(sanPhamChiTietRepository.findById(productDetail.sanPhamChiTiet().getId()).orElseThrow().getSoLuong())
                .isEqualTo(5);
        assertThat(maGiamGiaRepository.findById(discount.getId()).orElseThrow().getSoLuongDaDung()).isZero();
    }

    @Test
    void adminCanOpenInvoicePages() throws Exception {
        NguoiDung customer = createCustomer("invoice-pages@example.com", true);
        HoaDon invoice = createInvoice(customer, "CHO_XAC_NHAN");

        mockMvc.perform(get("/admin/hoa-don")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/index"));

        mockMvc.perform(get("/admin/hoa-don/them")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/form"));

        mockMvc.perform(get("/admin/hoa-don/{id}/chi-tiet", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/chi-tiet/index"));

        mockMvc.perform(get("/admin/hoa-don/{id}/chi-tiet/them", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/chi-tiet/form"));
    }

    @Test
    void adminCanFilterInvoicesByCounterAndOnlineType() throws Exception {
        NguoiDung customer = createCustomer("invoice-type@example.com", true);
        HoaDon counterInvoice = createInvoice(customer, "CHO_XAC_NHAN");
        HoaDon onlineInvoice = createInvoice(customer, "CHO_XAC_NHAN");
        onlineInvoice.setDiaChiGiaoHang("Số 1 Trần Thái Tông");
        hoaDonRepository.save(onlineInvoice);

        assertThat(counterInvoice.getLoaiHoaDonHienThi()).isEqualTo("Tại quầy - Khách có tài khoản");
        assertThat(onlineInvoice.getLoaiHoaDonHienThi()).isEqualTo("Mua online - Khách có tài khoản");

        MvcResult counterResult = mockMvc.perform(get("/admin/hoa-don")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .param("loaiHoaDon", HoaDonTypeOptions.COUNTER))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/index"))
                .andExpect(model().attribute("loaiHoaDon", HoaDonTypeOptions.COUNTER))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<HoaDon> counterInvoices = (List<HoaDon>) counterResult.getModelAndView().getModel().get("hoaDons");
        assertThat(counterInvoices)
                .extracting(HoaDon::getId)
                .containsExactly(counterInvoice.getId());

        MvcResult onlineResult = mockMvc.perform(get("/admin/hoa-don")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .param("loaiHoaDon", HoaDonTypeOptions.ONLINE))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/index"))
                .andExpect(model().attribute("loaiHoaDon", HoaDonTypeOptions.ONLINE))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<HoaDon> onlineInvoices = (List<HoaDon>) onlineResult.getModelAndView().getModel().get("hoaDons");
        assertThat(onlineInvoices)
                .extracting(HoaDon::getId)
                .containsExactly(onlineInvoice.getId());
    }

    @Test
    void adminCanSearchInvoiceById() throws Exception {
        HoaDon expectedInvoice = new HoaDon();
        expectedInvoice.setTenKhachLe("Khách tìm theo ID");
        expectedInvoice.setTrangThaiDon("CHO_XAC_NHAN");
        expectedInvoice = hoaDonRepository.save(expectedInvoice);

        HoaDon anotherInvoice = new HoaDon();
        anotherInvoice.setTenKhachLe("Khách khác");
        anotherInvoice.setTrangThaiDon("DA_XAC_NHAN");
        anotherInvoice = hoaDonRepository.save(anotherInvoice);

        MvcResult result = mockMvc.perform(get("/admin/hoa-don")
                        .param("keyword", "#" + expectedInvoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hoa-don/index"))
                .andExpect(model().attribute("keyword", "#" + expectedInvoice.getId()))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<HoaDon> invoices = (List<HoaDon>) result.getModelAndView().getModel().get("hoaDons");
        assertThat(invoices).extracting(HoaDon::getId).containsExactly(expectedInvoice.getId());
        assertThat(invoices).extracting(HoaDon::getId).doesNotContain(anotherInvoice.getId());
    }

    @Test
    void adminCannotCreateInvalidInvoice() throws Exception {
        NguoiDung lockedCustomer = createCustomer("locked-invoice@example.com", false);

        mockMvc.perform(post("/admin/hoa-don/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", lockedCustomer.getId().toString())
                        .param("trangThaiDon", "CHO_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/them"))
                .andExpect(flash().attribute(
                        "error",
                        "Khách hàng đang bị khóa, không thể tạo hoặc cập nhật hóa đơn."));

        NguoiDung customer = createCustomer("invalid-status-invoice@example.com", true);
        mockMvc.perform(post("/admin/hoa-don/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("trangThaiDon", "SAI_TRANG_THAI"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/them"))
                .andExpect(flash().attribute("error", "Trạng thái hóa đơn không hợp lệ."));

        assertThat(hoaDonRepository.findAll()).isEmpty();
    }

    @Test
    void adminCanSelectDiscountAndInvoiceTotalUsesDiscount() throws Exception {
        NguoiDung customer = createCustomer("invoice-discount@example.com", true);
        MaGiamGia discount = createDiscount("SALE10", "PERCENT", "10", "300000", "1000000");
        ProductDetailData productDetail = createProductDetail("Giay Discount Invoice", "42", 10, "2500000");

        mockMvc.perform(post("/admin/hoa-don/them")
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idNguoiDung", customer.getId().toString())
                        .param("idMaGiamGia", discount.getId().toString())
                        .param("trangThaiDon", "CHO_XAC_NHAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don"));

        HoaDon invoice = hoaDonRepository.findAll().get(0);
        assertThat(invoice.getMaGiamGia().getId()).isEqualTo(discount.getId());

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/them", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"));

        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTongTien())
                .isEqualByComparingTo(new BigDecimal("4700000"));
    }

    @Test
    void adminCanCreateUpdateAndDeleteInvoiceDetailWithCalculatedTotal() throws Exception {
        NguoiDung customer = createCustomer("invoice-detail@example.com", true);
        HoaDon invoice = createInvoice(customer, "CHO_XAC_NHAN");
        ProductDetailData firstDetail = createProductDetail("Giay Invoice 1", "40", 10, "2500000");
        ProductDetailData secondDetail = createProductDetail("Giay Invoice 2", "41", 8, "3100000");

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/them", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", firstDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"));

        HoaDonChiTiet created = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(invoice).get(0);
        assertThat(created.getSanPhamChiTiet().getId()).isEqualTo(firstDetail.sanPhamChiTiet().getId());
        assertThat(created.getSoLuong()).isEqualTo(2);
        assertThat(created.getGia()).isEqualByComparingTo(new BigDecimal("2500000"));
        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTongTien())
                .isEqualByComparingTo(new BigDecimal("5000000"));

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/{idChiTiet}/sua", invoice.getId(), created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", secondDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"));

        HoaDonChiTiet updated = hoaDonChiTietRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getSanPhamChiTiet().getId()).isEqualTo(secondDetail.sanPhamChiTiet().getId());
        assertThat(updated.getSoLuong()).isEqualTo(3);
        assertThat(updated.getGia()).isEqualByComparingTo(new BigDecimal("3100000"));
        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTongTien())
                .isEqualByComparingTo(new BigDecimal("9300000"));

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/{idChiTiet}/xoa", invoice.getId(), created.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet"));

        assertThat(hoaDonChiTietRepository.findById(created.getId())).isEmpty();
        assertThat(hoaDonRepository.findById(invoice.getId()).orElseThrow().getTongTien())
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void adminCannotCreateInvalidInvoiceDetail() throws Exception {
        NguoiDung customer = createCustomer("invalid-invoice-detail@example.com", true);
        HoaDon invoice = createInvoice(customer, "CHO_XAC_NHAN");
        ProductDetailData productDetail = createProductDetail("Giay Invoice 1", "40", 5, "2500000");
        createInvoiceDetail(invoice, productDetail.sanPhamChiTiet(), 1);

        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/them", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", productDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet/them"))
                .andExpect(flash().attribute("error", "Sản phẩm này đã có trong hóa đơn."));

        ProductDetailData anotherDetail = createProductDetail("Giay Invoice 2", "41", 3, "2700000");
        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/them", invoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", anotherDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + invoice.getId() + "/chi-tiet/them"))
                .andExpect(flash().attribute("error", "Số lượng hóa đơn không được vượt quá tồn kho."));

        HoaDon confirmedInvoice = createInvoice(createCustomer("confirmed-invoice@example.com", true), "DA_XAC_NHAN");
        mockMvc.perform(post("/admin/hoa-don/{id}/chi-tiet/them", confirmedInvoice.getId())
                        .with(user("admin@beesport.com").roles("ADMIN"))
                        .with(csrf())
                        .param("idSanPhamChiTiet", anotherDetail.sanPhamChiTiet().getId().toString())
                        .param("soLuong", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/hoa-don/" + confirmedInvoice.getId() + "/chi-tiet/them"))
                .andExpect(flash().attribute(
                        "error",
                        "Chỉ được chỉnh sửa chi tiết của hóa đơn chờ xác nhận."));
    }

    private NguoiDung createCustomer(String email, boolean active) {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setVaiTro(findOrCreateRole("KHACH_HANG", "KHÁCH HÀNG"));
        nguoiDung.setHoTen("Khách Hàng Test");
        nguoiDung.setEmail(email);
        nguoiDung.setMatKhau(passwordEncoder.encode("123456"));
        nguoiDung.setTrangThai(active);
        return nguoiDungRepository.save(nguoiDung);
    }

    private HoaDon createInvoice(NguoiDung customer, String status) {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setNguoiDung(customer);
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

    private ProductDetailData createProductDetail(String productName, String sizeName, int stock, String price) {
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
        hoaDonChiTietRepository.deleteAll();
        hoaDonRepository.deleteAll();
        maGiamGiaRepository.deleteAll();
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
