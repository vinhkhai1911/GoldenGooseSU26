package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.entity.NapTien;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.RutTien;
import com.example.datn_su26.repository.NapTienRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.RutTienRepository;
import com.example.datn_su26.service.ThongBaoService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/nap-tien")
public class AdminNapTienController {

    private final NapTienRepository napTienRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final RutTienRepository rutTienRepository;
    private final ThongBaoService thongBaoService;

    public AdminNapTienController(
            NapTienRepository napTienRepository,
            NguoiDungRepository nguoiDungRepository,
            RutTienRepository rutTienRepository,
            ThongBaoService thongBaoService) {
        this.napTienRepository = napTienRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.rutTienRepository = rutTienRepository;
        this.thongBaoService = thongBaoService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("items", napTienRepository.findAllByOrderByIdDesc());
        model.addAttribute("withdrawals", rutTienRepository.findAllByOrderByIdDesc());
        return "admin/nap-tien/index";
    }

    @PostMapping("/rut-tien/{idRutTien}/xac-nhan")
    @Transactional
    public String confirmWithdrawal(@PathVariable Integer idRutTien, HttpServletRequest request,
                                    RedirectAttributes redirectAttributes) {
        RutTien withdrawal = rutTienRepository.findById(idRutTien).orElse(null);
        if (withdrawal == null || !RutTien.PENDING.equals(withdrawal.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Yêu cầu rút tiền không tồn tại hoặc đã được xử lý.");
            return redirectWithClientKey(request, "/admin/nap-tien");
        }
        withdrawal.setTrangThai(RutTien.TRANSFERRED);
        withdrawal.setNgayXuLy(LocalDateTime.now());
        rutTienRepository.save(withdrawal);
        thongBaoService.notifyCustomer(withdrawal.getNguoiDung(), "Rút tiền thành công",
                "Yêu cầu rút " + String.format(Locale.ROOT, "%,.0f VND", withdrawal.getSoTien()) + " đã được chuyển khoản.",
                "/khach-hang/rut-tien");
        redirectAttributes.addFlashAttribute("success", "Đã xác nhận chuyển khoản cho khách hàng.");
        return redirectWithClientKey(request, "/admin/nap-tien");
    }

    @PostMapping("/rut-tien/{idRutTien}/tu-choi")
    @Transactional
    public String rejectWithdrawal(@PathVariable Integer idRutTien,
                                   @org.springframework.web.bind.annotation.RequestParam(name = "lyDo", required = false) String lyDo,
                                   HttpServletRequest request, RedirectAttributes redirectAttributes) {
        RutTien withdrawal = rutTienRepository.findById(idRutTien).orElse(null);
        if (withdrawal == null || !RutTien.PENDING.equals(withdrawal.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Yêu cầu rút tiền không tồn tại hoặc đã được xử lý.");
            return redirectWithClientKey(request, "/admin/nap-tien");
        }
        NguoiDung customer = withdrawal.getNguoiDung();
        customer.setSoDu(customer.getSoDu().add(withdrawal.getSoTien()));
        nguoiDungRepository.save(customer);
        withdrawal.setTrangThai(RutTien.REJECTED);
        withdrawal.setLyDoTuChoi(lyDo);
        withdrawal.setNgayXuLy(LocalDateTime.now());
        rutTienRepository.save(withdrawal);
        thongBaoService.notifyCustomer(customer, "Yêu cầu rút tiền bị từ chối",
                "Số tiền đã được hoàn lại vào ví của bạn." + (lyDo == null || lyDo.isBlank() ? "" : " Lý do: " + lyDo),
                "/khach-hang/rut-tien");
        redirectAttributes.addFlashAttribute("success", "Đã từ chối yêu cầu và hoàn tiền về ví khách hàng.");
        return redirectWithClientKey(request, "/admin/nap-tien");
    }

    @GetMapping("/{idNapTien}")
    public String detail(
            @PathVariable Integer idNapTien,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {
        NapTien napTien = napTienRepository.findById(idNapTien).orElse(null);
        if (napTien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu nạp tiền.");
            return redirectWithClientKey(request, "/admin/nap-tien");
        }
        model.addAttribute("napTien", napTien);
        return "admin/nap-tien/chi-tiet";
    }

    @PostMapping("/{idNapTien}/xac-nhan")
    @Transactional
    public String confirm(
            @PathVariable Integer idNapTien,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        NapTien napTien = napTienRepository.findById(idNapTien).orElse(null);
        if (napTien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu nạp tiền.");
            return redirectWithClientKey(request, "/admin/nap-tien");
        }
        if (!NapTien.PENDING.equals(napTien.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Yêu cầu nạp tiền này đã được xử lý.");
            return redirectWithClientKey(request, "/admin/nap-tien/" + idNapTien);
        }

        NguoiDung customer = napTien.getNguoiDung();
        customer.setSoDu(customer.getSoDu().add(napTien.getSoTien()));
        nguoiDungRepository.save(customer);

        napTien.setTrangThai(NapTien.COMPLETED);
        napTienRepository.save(napTien);

        thongBaoService.notifyCustomer(
                customer,
                "Nạp tiền thành công",
                "Yêu cầu nạp " + formatMoney(napTien) + " đã được xác nhận.",
                "/khach-hang/nap-tien/" + napTien.getId());
        redirectAttributes.addFlashAttribute("success", "Đã xác nhận và cộng tiền vào tài khoản khách hàng.");
        return redirectWithClientKey(request, "/admin/nap-tien/" + idNapTien);
    }

    @PostMapping("/{idNapTien}/tu-choi")
    @Transactional
    public String reject(
            @PathVariable Integer idNapTien,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        NapTien napTien = napTienRepository.findById(idNapTien).orElse(null);
        if (napTien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu nạp tiền.");
            return redirectWithClientKey(request, "/admin/nap-tien");
        }
        if (!NapTien.PENDING.equals(napTien.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Yêu cầu nạp tiền này đã được xử lý.");
            return redirectWithClientKey(request, "/admin/nap-tien/" + idNapTien);
        }

        napTien.setTrangThai(NapTien.CANCELLED);
        napTienRepository.save(napTien);

        thongBaoService.notifyCustomer(
                napTien.getNguoiDung(),
                "Yêu cầu nạp tiền bị từ chối",
                "Yêu cầu nạp " + formatMoney(napTien) + " đã bị từ chối.",
                "/khach-hang/nap-tien/" + napTien.getId());
        redirectAttributes.addFlashAttribute("success", "Đã từ chối yêu cầu nạp tiền.");
        return redirectWithClientKey(request, "/admin/nap-tien/" + idNapTien);
    }

    private String formatMoney(NapTien napTien) {
        return String.format(Locale.ROOT, "%,.0f VND", napTien.getSoTien());
    }

    private String redirectWithClientKey(HttpServletRequest request, String path) {
        return "redirect:" + ShoppingClientContext.appendClientKey(request, path);
    }
}
