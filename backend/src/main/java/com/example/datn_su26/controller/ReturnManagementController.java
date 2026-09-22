package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.entity.ChiTietTraHang;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.LichSuTraHang;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.SanPhamChiTiet;
import com.example.datn_su26.entity.SanPhamHoanTra;
import com.example.datn_su26.entity.YeuCauTraHang;
import com.example.datn_su26.repository.ChiTietTraHangRepository;
import com.example.datn_su26.repository.AnhMinhChungTraHangRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.LichSuTraHangRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.SanPhamChiTietRepository;
import com.example.datn_su26.repository.SanPhamHoanTraRepository;
import com.example.datn_su26.repository.YeuCauTraHangRepository;
import com.example.datn_su26.service.ThongBaoService;
import com.example.datn_su26.service.HoaDonStatusService;
import com.example.datn_su26.service.OrderStatusEmailService;
import com.example.datn_su26.util.ThanhToanOptions;
import com.example.datn_su26.util.HoanTienOptions;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping({"/admin/tra-hang", "/nhan-vien/tra-hang"})
public class ReturnManagementController {

    private final YeuCauTraHangRepository yeuCauTraHangRepository;
    private final AnhMinhChungTraHangRepository anhMinhChungTraHangRepository;
    private final HoaDonRepository hoaDonRepository;
    private final ChiTietTraHangRepository chiTietTraHangRepository;
    private final LichSuTraHangRepository lichSuTraHangRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final SanPhamHoanTraRepository sanPhamHoanTraRepository;
    private final ThongBaoService thongBaoService;
    private final OrderStatusEmailService orderStatusEmailService;

    public ReturnManagementController(
            YeuCauTraHangRepository yeuCauTraHangRepository,
            AnhMinhChungTraHangRepository anhMinhChungTraHangRepository,
            HoaDonRepository hoaDonRepository,
            ChiTietTraHangRepository chiTietTraHangRepository,
            LichSuTraHangRepository lichSuTraHangRepository,
            NguoiDungRepository nguoiDungRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            SanPhamHoanTraRepository sanPhamHoanTraRepository,
            ThongBaoService thongBaoService,
            OrderStatusEmailService orderStatusEmailService) {
        this.yeuCauTraHangRepository = yeuCauTraHangRepository;
        this.anhMinhChungTraHangRepository = anhMinhChungTraHangRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.chiTietTraHangRepository = chiTietTraHangRepository;
        this.lichSuTraHangRepository = lichSuTraHangRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.sanPhamHoanTraRepository = sanPhamHoanTraRepository;
        this.thongBaoService = thongBaoService;
        this.orderStatusEmailService = orderStatusEmailService;
    }

    @GetMapping
    public String index(@RequestParam(name = "page", defaultValue = "0") int page, Model model, HttpServletRequest request) {
        Page<YeuCauTraHang> returnPage = yeuCauTraHangRepository.findAllByOrderByIdDesc(
                PageRequest.of(Math.max(page, 0), 10));
        model.addAttribute("items", returnPage.getContent());
        model.addAttribute("returnPage", returnPage);
        model.addAttribute("basePath", basePath(request));
        return "admin/tra-hang/index";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Integer id, Model model, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        YeuCauTraHang item = yeuCauTraHangRepository.findById(id).orElse(null);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng.");
            return redirect(request, basePath(request));
        }
        model.addAttribute("item", item);
        model.addAttribute("evidenceImages", anhMinhChungTraHangRepository
                .findByYeuCauTraHangOrderByThuTuAscIdAsc(item));
        model.addAttribute("details", chiTietTraHangRepository.findByYeuCauTraHangOrderByIdAsc(item));
        model.addAttribute("histories", lichSuTraHangRepository.findByYeuCauTraHangOrderByIdAsc(item));
        model.addAttribute("basePath", basePath(request));
        return "admin/tra-hang/chi-tiet";
    }

    @GetMapping("/san-pham-hoan-tra")
    public String returnedProducts(Model model, HttpServletRequest request) {
        model.addAttribute("items", sanPhamHoanTraRepository.findAllByOrderByIdDesc());
        model.addAttribute("basePath", basePath(request));
        return "admin/tra-hang/san-pham-hoan-tra";
    }

    @PostMapping("/{id}/trang-thai")
    @Transactional
    public String updateStatus(
            @PathVariable Integer id,
            @RequestParam String trangThai,
            @RequestParam(name = "ghiChu", required = false) String ghiChu,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        YeuCauTraHang item = yeuCauTraHangRepository.findById(id).orElse(null);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng.");
            return redirect(request, basePath(request));
        }
        if (YeuCauTraHang.TU_CHOI.equals(trangThai)) {
            item.setLyDoTuChoi(ghiChu);
        }
        if (YeuCauTraHang.DANG_KIEM_TRA.equals(trangThai)) {
            item.setKetQuaKiemTra(ghiChu);
        }
        item.setTrangThai(trangThai);
        yeuCauTraHangRepository.save(item);
        addHistory(item, trangThai, ghiChu == null || ghiChu.isBlank() ? item.getTrangThaiHienThi() : ghiChu);
        notifyCustomer(item, "Cập nhật yêu cầu trả hàng", "Yêu cầu " + item.getMaYeuCau() + ": " + item.getTrangThaiHienThi());
        orderStatusEmailService.sendReturnStatusUpdate(item);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật trạng thái yêu cầu trả hàng.");
        return redirect(request, basePath(request) + "/" + id);
    }

    @PostMapping("/{id}/hoan-tien")
    @Transactional
    public String refund(
            @PathVariable Integer id,
            @RequestParam(name = "sanPhamLoi", defaultValue = "false") boolean sanPhamLoi,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        YeuCauTraHang item = yeuCauTraHangRepository.findById(id).orElse(null);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng.");
            return redirect(request, basePath(request));
        }
        if (YeuCauTraHang.DA_HOAN_TIEN.equals(item.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Yêu cầu này đã được hoàn tiền và đã xử lý kho.");
            return redirect(request, basePath(request) + "/" + id);
        }
        BigDecimal refundAmount = item.getSoTienHoan();
        if (!HoanTienOptions.isValidMethod(item.getPhuongThucHoan())) {
            redirectAttributes.addFlashAttribute("error", "Khách hàng chưa chọn phương thức hoàn tiền.");
            return redirect(request, basePath(request) + "/" + id);
        }
        String phuongThucHoan = item.getPhuongThucHoan();
        NguoiDung customer = item.getNguoiDung();
        if (customer != null && HoanTienOptions.WALLET.equals(phuongThucHoan)) {
            customer.setSoDu(customer.getSoDu().add(refundAmount));
            nguoiDungRepository.save(customer);
        }
        boolean defective = sanPhamLoi || isDefectiveReturn(item);
        for (ChiTietTraHang detail : chiTietTraHangRepository.findByYeuCauTraHangOrderByIdAsc(item)) {
            if (detail.getHoaDonChiTiet().getSanPhamChiTiet() == null) {
                continue;
            }
            if (defective) {
                SanPhamHoanTra returnedProduct = new SanPhamHoanTra();
                returnedProduct.setChiTietTraHang(detail);
                returnedProduct.setSanPhamChiTiet(detail.getHoaDonChiTiet().getSanPhamChiTiet());
                returnedProduct.setSoLuong(detail.getSoLuong());
                returnedProduct.setLyDo(item.getLyDo());
                sanPhamHoanTraRepository.save(returnedProduct);
            } else if (Boolean.TRUE.equals(detail.getNhapLaiKho())) {
                SanPhamChiTiet variant = detail.getHoaDonChiTiet().getSanPhamChiTiet();
                variant.setSoLuong((variant.getSoLuong() == null ? 0 : variant.getSoLuong()) + detail.getSoLuong());
                sanPhamChiTietRepository.save(variant);
            }
        }
        item.setPhuongThucHoan(phuongThucHoan);
        item.setTrangThai(YeuCauTraHang.DA_HOAN_TIEN);
        yeuCauTraHangRepository.save(item);
        HoaDon hoaDon = item.getHoaDon();
        if (hoaDon != null) {
            hoaDon.setTrangThaiDon(HoaDonStatusService.REFUNDED_STATUS);
            hoaDon.setTrangThaiThanhToan(ThanhToanOptions.REFUNDED);
            hoaDonRepository.save(hoaDon);
        }
        addHistory(item, YeuCauTraHang.DA_HOAN_TIEN, "Đã hoàn " + refundAmount + " VND bằng " + phuongThucHoan + ".");
        notifyCustomer(item, "Đã hoàn tiền", "Yêu cầu trả hàng " + item.getMaYeuCau() + " đã được hoàn tiền.");
        orderStatusEmailService.sendReturnStatusUpdate(item);
        redirectAttributes.addFlashAttribute("success", "Đã hoàn tiền và cập nhật kho.");
        return redirect(request, basePath(request) + "/" + id);
    }

    private void addHistory(YeuCauTraHang item, String status, String content) {
        LichSuTraHang history = new LichSuTraHang();
        history.setYeuCauTraHang(item);
        history.setTrangThai(status);
        history.setNoiDung(content);
        lichSuTraHangRepository.save(history);
    }

    private void notifyCustomer(YeuCauTraHang item, String title, String content) {
        if (item.getNguoiDung() != null) {
            thongBaoService.notifyCustomer(item.getNguoiDung(), title, content, "/khach-hang/don-hang/" + item.getHoaDon().getId());
        }
    }

    private boolean isDefectiveReturn(YeuCauTraHang item) {
        return item != null && item.getLyDo() != null && item.getLyDo().toLowerCase().contains("lỗi");
    }

    private String basePath(HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + "/nhan-vien")
                ? "/nhan-vien/tra-hang"
                : "/admin/tra-hang";
    }

    private String redirect(HttpServletRequest request, String path) {
        return "redirect:" + ShoppingClientContext.appendClientKey(request, path);
    }
}
