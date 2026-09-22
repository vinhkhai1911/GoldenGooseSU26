package com.example.datn_su26.controller;

import com.example.datn_su26.dto.HoaDonChiTietForm;
import com.example.datn_su26.entity.ChiTietTraHang;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.LichSuTraHang;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.YeuCauTraHang;
import com.example.datn_su26.repository.ChiTietTraHangRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.LichSuTraHangRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.YeuCauTraHangRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.HoaDonTotalService;
import com.example.datn_su26.service.OrderStatusEmailService;
import com.example.datn_su26.service.ThongBaoService;
import com.example.datn_su26.util.HoaDonStatusOptions;
import com.example.datn_su26.util.HoanTienOptions;
import com.example.datn_su26.util.ThanhToanOptions;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/hoa-don/{idHoaDon}/chi-tiet")
public class HoaDonChiTietController {

    private static final String COMPLETED_STATUS_LOCK_MESSAGE =
            "Hóa đơn tại quầy đã thanh toán hoặc đơn hàng đã hoàn thành, không thể sửa trạng thái.";

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final YeuCauTraHangRepository yeuCauTraHangRepository;
    private final ChiTietTraHangRepository chiTietTraHangRepository;
    private final LichSuTraHangRepository lichSuTraHangRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final DatabaseIdentityService databaseIdentityService;
    private final HoaDonTotalService hoaDonTotalService;
    private final HoaDonStatusService hoaDonStatusService;
    private final OrderStatusEmailService orderStatusEmailService;
    private final ThongBaoService thongBaoService;

    public HoaDonChiTietController(
            HoaDonRepository hoaDonRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            YeuCauTraHangRepository yeuCauTraHangRepository,
            ChiTietTraHangRepository chiTietTraHangRepository,
            LichSuTraHangRepository lichSuTraHangRepository,
            NguoiDungRepository nguoiDungRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            DatabaseIdentityService databaseIdentityService,
            HoaDonTotalService hoaDonTotalService,
            HoaDonStatusService hoaDonStatusService,
            OrderStatusEmailService orderStatusEmailService,
            ThongBaoService thongBaoService) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.yeuCauTraHangRepository = yeuCauTraHangRepository;
        this.chiTietTraHangRepository = chiTietTraHangRepository;
        this.lichSuTraHangRepository = lichSuTraHangRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.databaseIdentityService = databaseIdentityService;
        this.hoaDonTotalService = hoaDonTotalService;
        this.hoaDonStatusService = hoaDonStatusService;
        this.orderStatusEmailService = orderStatusEmailService;
        this.thongBaoService = thongBaoService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(
            @PathVariable Integer idHoaDon,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "in", defaultValue = "false") boolean autoPrint,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }
        if (hoaDon.isHoaDonNhapTaiQuayRong()) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Đây là hóa đơn nháp tại quầy, chưa có khách hàng hoặc sản phẩm. Vui lòng tiếp tục xử lý tại màn hình bán hàng tại quầy.");
            return "redirect:/nhan-vien/ban-hang-tai-quay?hoaDonId=" + idHoaDon;
        }

        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<HoaDonChiTiet> receiptItems = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        List<HoaDonChiTiet> items = StringUtils.hasText(trimmedKeyword)
                ? hoaDonChiTietRepository.searchByHoaDonAndKeyword(hoaDon, trimmedKeyword)
                : receiptItems;

        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("items", items);
        model.addAttribute("receiptItems", receiptItems);
        model.addAttribute("subtotal", hoaDonTotalService.calculateSubtotal(hoaDon));
        model.addAttribute("discountAmount", hoaDonTotalService.calculateDiscountAmount(hoaDon));
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("canUpdateStatus", !isCompletedOrder(hoaDon));
        model.addAttribute("autoPrint", autoPrint);
        addReturnRequestAttributes(model, hoaDon);
        addShippingStatusAttributes(model, hoaDon);
        return "admin/hoa-don/chi-tiet/index";
    }

    @PostMapping("/tra-hang/{idTraHang}/trang-thai")
    @Transactional
    public String updateReturnStatus(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idTraHang,
            @RequestParam String trangThai,
            @RequestParam(name = "ghiChu", required = false) String ghiChu,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        YeuCauTraHang item = findReturnRequest(hoaDon, idTraHang);
        if (hoaDon == null || item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng của hóa đơn này.");
            return redirectToInvoiceDetail(idHoaDon);
        }
        if (YeuCauTraHang.TU_CHOI.equals(trangThai)) {
            item.setLyDoTuChoi(ghiChu);
        }
        if (YeuCauTraHang.DANG_KIEM_TRA.equals(trangThai)) {
            item.setKetQuaKiemTra(ghiChu);
        }
        item.setTrangThai(trangThai);
        yeuCauTraHangRepository.save(item);
        addReturnHistory(item, trangThai, StringUtils.hasText(ghiChu) ? ghiChu : item.getTrangThaiHienThi());
        notifyReturnCustomer(item, "Cập nhật yêu cầu trả hàng",
                "Yêu cầu " + item.getMaYeuCau() + ": " + item.getTrangThaiHienThi());
        orderStatusEmailService.sendReturnStatusUpdate(item);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật trạng thái yêu cầu trả hàng.");
        return redirectToInvoiceDetail(idHoaDon);
    }

    @PostMapping("/tra-hang/{idTraHang}/hoan-tien")
    @Transactional
    public String refundReturnRequest(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idTraHang,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        YeuCauTraHang item = findReturnRequest(hoaDon, idTraHang);
        if (hoaDon == null || item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng của hóa đơn này.");
            return redirectToInvoiceDetail(idHoaDon);
        }

        BigDecimal refundAmount = item.getSoTienHoan();
        if (!HoanTienOptions.isValidMethod(item.getPhuongThucHoan())) {
            redirectAttributes.addFlashAttribute("error", "Khách hàng chưa chọn phương thức hoàn tiền.");
            return redirectToInvoiceDetail(idHoaDon);
        }
        String phuongThucHoan = item.getPhuongThucHoan();
        NguoiDung customer = item.getNguoiDung();
        if (customer != null && HoanTienOptions.WALLET.equals(phuongThucHoan)) {
            customer.setSoDu(customer.getSoDu().add(refundAmount));
            nguoiDungRepository.save(customer);
        }
        for (ChiTietTraHang detail : chiTietTraHangRepository.findByYeuCauTraHangOrderByIdAsc(item)) {
            if (Boolean.TRUE.equals(detail.getNhapLaiKho()) && detail.getHoaDonChiTiet().getSanPhamChiTiet() != null) {
                SanPhamChiTiet variant = detail.getHoaDonChiTiet().getSanPhamChiTiet();
                variant.setSoLuong((variant.getSoLuong() == null ? 0 : variant.getSoLuong()) + detail.getSoLuong());
                sanPhamChiTietRepository.save(variant);
            }
        }

        item.setPhuongThucHoan(phuongThucHoan);
        item.setTrangThai(YeuCauTraHang.DA_HOAN_TIEN);
        yeuCauTraHangRepository.save(item);
        hoaDon.setTrangThaiDon(HoaDonStatusService.REFUNDED_STATUS);
        hoaDon.setTrangThaiThanhToan(ThanhToanOptions.REFUNDED);
        hoaDonRepository.save(hoaDon);
        addReturnHistory(item, YeuCauTraHang.DA_HOAN_TIEN, "Đã hoàn " + refundAmount + " VND bằng " + phuongThucHoan + ".");
        notifyReturnCustomer(item, "Đã hoàn tiền",
                "Yêu cầu trả hàng " + item.getMaYeuCau() + " đã được hoàn tiền.");
        orderStatusEmailService.sendReturnStatusUpdate(item);
        redirectAttributes.addFlashAttribute("success", "Đã hoàn tiền và cập nhật kho.");
        return redirectToInvoiceDetail(idHoaDon);
    }

    @PostMapping("/trang-thai")
    public String updateStatus(
            @PathVariable Integer idHoaDon,
            @RequestParam(name = "trangThaiDon", required = false) String trangThaiDon,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }
        if (isCompletedOrder(hoaDon)) {
            redirectAttributes.addFlashAttribute("error", COMPLETED_STATUS_LOCK_MESSAGE);
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }
        if (!HoaDonStatusOptions.isManagementStatus(trangThaiDon)) {
            redirectAttributes.addFlashAttribute("error", "Trạng thái hóa đơn không hợp lệ.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        boolean statusChanged = !trangThaiDon.equals(hoaDon.getTrangThaiDon());
        boolean cancelled;
        try {
            cancelled = hoaDonStatusService.updateStatus(hoaDon, trangThaiDon);
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }
        thongBaoService.notifyCustomer(
                hoaDon,
                "Cập nhật đơn hàng #" + hoaDon.getId(),
                "Đơn hàng của bạn hiện ở trạng thái: " + hoaDon.getTrangThaiHienThi() + ".");
        if (statusChanged) {
            orderStatusEmailService.sendStatusUpdate(hoaDon);
        }
        redirectAttributes.addFlashAttribute(
                "success",
                cancelled
                        ? "Đã hủy đơn hàng và hoàn lại số lượng sản phẩm."
                        : "Cập nhật trạng thái đơn hàng thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    private boolean isCompletedOrder(HoaDon hoaDon) {
        return hoaDon != null && (hoaDon.isTaiQuayDaThanhToan()
                || HoaDonStatusService.COMPLETED_STATUS.equals(hoaDon.getTrangThaiDon())
                || HoaDonStatusService.REFUNDED_STATUS.equals(hoaDon.getTrangThaiDon()));
    }

    private void addShippingStatusAttributes(Model model, HoaDon hoaDon) {
        boolean canShip = hoaDonStatusService.canShip(hoaDon);
        model.addAttribute("canShipOrder", canShip);
        model.addAttribute("shippingBlockedMessage", HoaDonStatusService.SHIPPING_STOCK_BLOCK_MESSAGE);
        model.addAttribute("statusOptions", HoaDonStatusOptions.managementOptions(canShip));
    }

    private void addReturnRequestAttributes(Model model, HoaDon hoaDon) {
        List<YeuCauTraHang> returnRequests = yeuCauTraHangRepository.findByHoaDonOrderByIdDesc(hoaDon);
        Map<Integer, List<ChiTietTraHang>> returnDetailsByRequestId = new LinkedHashMap<>();
        Map<Integer, List<LichSuTraHang>> returnHistoriesByRequestId = new LinkedHashMap<>();
        for (YeuCauTraHang request : returnRequests) {
            returnDetailsByRequestId.put(request.getId(), chiTietTraHangRepository.findByYeuCauTraHangOrderByIdAsc(request));
            returnHistoriesByRequestId.put(request.getId(), lichSuTraHangRepository.findByYeuCauTraHangOrderByIdAsc(request));
        }
        model.addAttribute("returnRequests", returnRequests);
        model.addAttribute("returnDetailsByRequestId", returnDetailsByRequestId);
        model.addAttribute("returnHistoriesByRequestId", returnHistoriesByRequestId);
    }

    private YeuCauTraHang findReturnRequest(HoaDon hoaDon, Integer idTraHang) {
        if (hoaDon == null || idTraHang == null) {
            return null;
        }
        YeuCauTraHang item = yeuCauTraHangRepository.findById(idTraHang).orElse(null);
        if (item == null || item.getHoaDon() == null || !hoaDon.getId().equals(item.getHoaDon().getId())) {
            return null;
        }
        return item;
    }

    private void addReturnHistory(YeuCauTraHang item, String status, String content) {
        LichSuTraHang history = new LichSuTraHang();
        history.setYeuCauTraHang(item);
        history.setTrangThai(status);
        history.setNoiDung(content);
        lichSuTraHangRepository.save(history);
    }

    private void notifyReturnCustomer(YeuCauTraHang item, String title, String content) {
        if (item.getNguoiDung() != null && item.getHoaDon() != null) {
            thongBaoService.notifyCustomer(item.getNguoiDung(), title, content,
                    "/khach-hang/don-hang/" + item.getHoaDon().getId());
        }
    }

    private String redirectToInvoiceDetail(Integer idHoaDon) {
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    @GetMapping("/them")
    public String createForm(
            @PathVariable Integer idHoaDon,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new HoaDonChiTietForm());
        }
        addFormAttributes(model, hoaDon, "/admin/hoa-don/" + idHoaDon + "/chi-tiet/them", "Thêm chi tiết hóa đơn");
        return "admin/hoa-don/chi-tiet/form";
    }

    @PostMapping("/them")
    @Transactional
    public String create(
            @PathVariable Integer idHoaDon,
            @ModelAttribute("form") HoaDonChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/hoa-don/" + idHoaDon + "/chi-tiet/them",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng sản phẩm và số lượng.");
        }

        SanPhamChiTiet sanPhamChiTiet = findSanPhamChiTiet(form.getIdSanPhamChiTiet());
        String error = validate(form, hoaDon, sanPhamChiTiet, null);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, "/admin/hoa-don/" + idHoaDon + "/chi-tiet/them", error);
        }

        HoaDonChiTiet item = new HoaDonChiTiet();
        applyForm(item, hoaDon, sanPhamChiTiet, form);
        reserveStock(sanPhamChiTiet, form.getSoLuong());
        hoaDonChiTietRepository.save(item);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Thêm chi tiết hóa đơn thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    @GetMapping("/{idChiTiet}/sua")
    public String updateForm(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            Model model,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết hóa đơn.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(item));
        }
        addFormAttributes(
                model,
                hoaDon,
                "/admin/hoa-don/" + idHoaDon + "/chi-tiet/" + idChiTiet + "/sua",
                "Cập nhật chi tiết hóa đơn");
        return "admin/hoa-don/chi-tiet/form";
    }

    @PostMapping("/{idChiTiet}/sua")
    @Transactional
    public String update(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            @ModelAttribute("form") HoaDonChiTietForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết hóa đơn.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        form.setId(idChiTiet);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/hoa-don/" + idHoaDon + "/chi-tiet/" + idChiTiet + "/sua",
                    "Dữ liệu nhập không hợp lệ. Vui lòng chọn đúng sản phẩm và số lượng.");
        }

        SanPhamChiTiet sanPhamChiTiet = findSanPhamChiTiet(form.getIdSanPhamChiTiet());
        String error = validate(form, hoaDon, sanPhamChiTiet, item);
        if (error != null) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    "/admin/hoa-don/" + idHoaDon + "/chi-tiet/" + idChiTiet + "/sua",
                    error);
        }

        releaseStock(item.getSanPhamChiTiet(), item.getSoLuong());
        applyForm(item, hoaDon, sanPhamChiTiet, form);
        reserveStock(sanPhamChiTiet, form.getSoLuong());
        hoaDonChiTietRepository.save(item);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Cập nhật chi tiết hóa đơn thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    @PostMapping("/{idChiTiet}/xoa")
    @Transactional
    public String delete(
            @PathVariable Integer idHoaDon,
            @PathVariable Integer idChiTiet,
            RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = findHoaDon(idHoaDon);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hóa đơn.");
            return "redirect:/admin/hoa-don";
        }
        if (!hoaDon.isChoXacNhan()) {
            redirectAttributes.addFlashAttribute("error", "Chỉ được chỉnh sửa chi tiết của hóa đơn chờ xác nhận.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        HoaDonChiTiet item = findItem(hoaDon, idChiTiet);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chi tiết hóa đơn.");
            return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
        }

        releaseStock(item.getSanPhamChiTiet(), item.getSoLuong());
        hoaDonChiTietRepository.delete(item);
        databaseIdentityService.keepNextIdentityAfterDeletedId("hoa_don_chi_tiet", "id_hdct", idChiTiet);
        hoaDonTotalService.updateInvoiceTotal(hoaDon);
        redirectAttributes.addFlashAttribute("success", "Xóa chi tiết hóa đơn thành công.");
        return "redirect:/admin/hoa-don/" + idHoaDon + "/chi-tiet";
    }

    private void applyForm(
            HoaDonChiTiet item,
            HoaDon hoaDon,
            SanPhamChiTiet sanPhamChiTiet,
            HoaDonChiTietForm form) {
        item.setHoaDon(hoaDon);
        item.setSanPhamChiTiet(sanPhamChiTiet);
        item.setSoLuong(form.getSoLuong());
        item.setGia(sanPhamChiTiet.getGiaBan());
    }

    private HoaDonChiTietForm toForm(HoaDonChiTiet item) {
        HoaDonChiTietForm form = new HoaDonChiTietForm();
        form.setId(item.getId());
        form.setIdSanPhamChiTiet(item.getSanPhamChiTiet() == null ? null : item.getSanPhamChiTiet().getId());
        form.setSoLuong(item.getSoLuong());
        return form;
    }

    private void addFormAttributes(Model model, HoaDon hoaDon, String formAction, String pageTitle) {
        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("sanPhamChiTiets", sanPhamChiTietRepository.findAllByOrderByIdDesc());
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
    }

    private String redirectWithFormError(
            HoaDonChiTietForm form,
            RedirectAttributes redirectAttributes,
            String redirectPath,
            String message) {
        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("form", form);
        return "redirect:" + redirectPath;
    }

    private String validate(
            HoaDonChiTietForm form,
            HoaDon hoaDon,
            SanPhamChiTiet sanPhamChiTiet,
            HoaDonChiTiet currentItem) {
        if (!hoaDon.isChoXacNhan()) {
            return "Chỉ được chỉnh sửa chi tiết của hóa đơn chờ xác nhận.";
        }
        if (sanPhamChiTiet == null) {
            return "Vui lòng chọn sản phẩm.";
        }
        if (!sanPhamChiTiet.isDangHoatDong()) {
            return "Sản phẩm chi tiết đã ngừng hoạt động.";
        }
        if (sanPhamChiTiet.getSanPham() == null || !sanPhamChiTiet.getSanPham().isDangHoatDong()) {
            return "Sản phẩm đã ngừng hoạt động.";
        }
        if (sanPhamChiTiet.getGiaBan() == null || sanPhamChiTiet.getGiaBan().compareTo(BigDecimal.ZERO) <= 0) {
            return "Sản phẩm chưa có giá bán hợp lệ.";
        }
        if (form.getSoLuong() == null) {
            return "Số lượng không được để trống.";
        }
        if (form.getSoLuong() <= 0) {
            return "Số lượng phải lớn hơn 0.";
        }
        int tonKho = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        int currentQuantity = getCurrentReservedQuantity(currentItem, sanPhamChiTiet);
        if (form.getSoLuong() > tonKho + currentQuantity) {
            return "Số lượng hóa đơn không được vượt quá tồn kho.";
        }

        Integer currentId = currentItem == null ? null : currentItem.getId();
        boolean duplicated = currentId == null
                ? hoaDonChiTietRepository.existsByHoaDonAndSanPhamChiTiet(hoaDon, sanPhamChiTiet)
                : hoaDonChiTietRepository.existsByHoaDonAndSanPhamChiTietAndIdNot(
                        hoaDon, sanPhamChiTiet, currentId);
        if (duplicated) {
            return "Sản phẩm này đã có trong hóa đơn.";
        }
        return null;
    }

    private int getCurrentReservedQuantity(HoaDonChiTiet currentItem, SanPhamChiTiet sanPhamChiTiet) {
        if (currentItem == null
                || currentItem.getSanPhamChiTiet() == null
                || currentItem.getSanPhamChiTiet().getId() == null
                || sanPhamChiTiet == null
                || !currentItem.getSanPhamChiTiet().getId().equals(sanPhamChiTiet.getId())) {
            return 0;
        }
        return currentItem.getSoLuong() == null ? 0 : currentItem.getSoLuong();
    }

    private void reserveStock(SanPhamChiTiet sanPhamChiTiet, Integer quantity) {
        if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
            return;
        }

        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        sanPhamChiTiet.setSoLuong(stock - quantity);
        sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    private void releaseStock(SanPhamChiTiet sanPhamChiTiet, Integer quantity) {
        if (sanPhamChiTiet == null || quantity == null || quantity <= 0) {
            return;
        }

        int stock = sanPhamChiTiet.getSoLuong() == null ? 0 : sanPhamChiTiet.getSoLuong();
        sanPhamChiTiet.setSoLuong(stock + quantity);
        sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    private HoaDon findHoaDon(Integer idHoaDon) {
        return idHoaDon == null ? null : hoaDonRepository.findById(idHoaDon).orElse(null);
    }

    private HoaDonChiTiet findItem(HoaDon hoaDon, Integer idChiTiet) {
        return idChiTiet == null ? null : hoaDonChiTietRepository.findByIdAndHoaDon(idChiTiet, hoaDon).orElse(null);
    }

    private SanPhamChiTiet findSanPhamChiTiet(Integer idSanPhamChiTiet) {
        return idSanPhamChiTiet == null ? null : sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
    }
}
