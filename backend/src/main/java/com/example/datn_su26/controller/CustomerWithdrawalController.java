package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.RutTien;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.RutTienRepository;
import com.example.datn_su26.service.ThongBaoService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomerWithdrawalController {
    private static final BigDecimal MIN_WITHDRAWAL = BigDecimal.valueOf(10_000);
    private static final BigDecimal MAX_WITHDRAWAL = BigDecimal.valueOf(100_000_000);
    private static final List<String> BANKS = List.of(
            "ACB", "Agribank", "BIDV", "HDBank", "LPBank", "MB Bank", "MSB",
            "Nam A Bank", "OCB", "Sacombank", "SeABank", "SHB", "Techcombank",
            "TPBank", "VIB", "VietABank", "VietBank", "VietCapital Bank",
            "Vietcombank", "VietinBank", "VPBank");
    private final NguoiDungRepository nguoiDungRepository;
    private final RutTienRepository rutTienRepository;
    private final ThongBaoService thongBaoService;

    public CustomerWithdrawalController(NguoiDungRepository nguoiDungRepository, RutTienRepository rutTienRepository,
                                        ThongBaoService thongBaoService) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.rutTienRepository = rutTienRepository;
        this.thongBaoService = thongBaoService;
    }

    @GetMapping("/khach-hang/rut-tien")
    public String index(@AuthenticationPrincipal SneakerUserDetails userDetails, HttpServletRequest request,
                        Model model, RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        if (customer == null) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để rút tiền.");
            return redirect(request, "/mua-hang/dang-nhap");
        }
        model.addAttribute("currentUser", customer);
        model.addAttribute("customerBalance", customer.getSoDu());
        model.addAttribute("withdrawalHistory", rutTienRepository.findByNguoiDungOrderByIdDesc(customer));
        model.addAttribute("clientKey", ShoppingClientContext.resolveClientKey(request));
        model.addAttribute("minWithdrawal", MIN_WITHDRAWAL);
        model.addAttribute("maxWithdrawal", MAX_WITHDRAWAL);
        model.addAttribute("banks", BANKS);
        return "khach-hang/rut-tien";
    }

    @PostMapping("/khach-hang/rut-tien")
    @Transactional
    public String create(@AuthenticationPrincipal SneakerUserDetails userDetails, @RequestParam BigDecimal soTien,
                         @RequestParam String tenNganHang, @RequestParam String soTaiKhoan,
                         @RequestParam String chuTaiKhoan, HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        if (customer == null) return redirect(request, "/mua-hang/dang-nhap");
        if (soTien == null || soTien.compareTo(MIN_WITHDRAWAL) < 0 || soTien.compareTo(MAX_WITHDRAWAL) > 0
                || !BANKS.contains(tenNganHang) || !StringUtils.hasText(soTaiKhoan) || !StringUtils.hasText(chuTaiKhoan)) {
            redirectAttributes.addFlashAttribute("error", "Thông tin rút tiền không hợp lệ.");
            return redirect(request, "/khach-hang/rut-tien");
        }
        if (customer.getSoDu().compareTo(soTien) < 0) {
            redirectAttributes.addFlashAttribute("error", "Số dư ví không đủ để tạo yêu cầu rút tiền.");
            return redirect(request, "/khach-hang/rut-tien");
        }
        customer.setSoDu(customer.getSoDu().subtract(soTien));
        nguoiDungRepository.save(customer);
        RutTien withdrawal = new RutTien();
        withdrawal.setMaYeuCau("RT" + System.currentTimeMillis());
        withdrawal.setNguoiDung(customer);
        withdrawal.setSoTien(soTien);
        withdrawal.setTenNganHang(tenNganHang.trim());
        withdrawal.setSoTaiKhoan(soTaiKhoan.trim());
        withdrawal.setChuTaiKhoan(chuTaiKhoan.trim());
        withdrawal.setTrangThai(RutTien.PENDING);
        RutTien saved = rutTienRepository.save(withdrawal);
        thongBaoService.notifyAdmins("Yêu cầu rút tiền mới", "Khách tạo yêu cầu rút " + soTien + " VND.",
                "/admin/nap-tien");
        redirectAttributes.addFlashAttribute("success", "Đã tạo yêu cầu rút tiền. Số tiền được tạm giữ đến khi xử lý.");
        return redirect(request, "/khach-hang/rut-tien");
    }

    @PostMapping("/khach-hang/rut-tien/{id}/huy")
    @Transactional
    public String cancel(@AuthenticationPrincipal SneakerUserDetails userDetails, @org.springframework.web.bind.annotation.PathVariable Integer id,
                         HttpServletRequest request, RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        RutTien withdrawal = customer == null ? null : rutTienRepository.findByIdAndNguoiDung(id, customer).orElse(null);
        if (withdrawal == null || !RutTien.PENDING.equals(withdrawal.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Không thể hủy yêu cầu rút tiền này.");
            return redirect(request, "/khach-hang/rut-tien");
        }
        customer.setSoDu(customer.getSoDu().add(withdrawal.getSoTien()));
        nguoiDungRepository.save(customer);
        withdrawal.setTrangThai(RutTien.CANCELLED);
        withdrawal.setNgayXuLy(LocalDateTime.now());
        rutTienRepository.save(withdrawal);
        redirectAttributes.addFlashAttribute("success", "Đã hủy yêu cầu và hoàn tiền về ví.");
        return redirect(request, "/khach-hang/rut-tien");
    }

    private NguoiDung findCustomer(SneakerUserDetails userDetails) {
        return userDetails == null ? null : nguoiDungRepository.findById(userDetails.getId()).orElse(null);
    }
    private String redirect(HttpServletRequest request, String path) {
        return "redirect:" + ShoppingClientContext.appendClientKey(request, path);
    }
}
