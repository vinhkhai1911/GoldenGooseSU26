package com.example.datn_su26.controller;

import com.example.datn_su26.entity.AnhMinhChungTraHang;
import com.example.datn_su26.entity.ChiTietTraHang;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.LichSuTraHang;
import com.example.datn_su26.entity.YeuCauTraHang;
import com.example.datn_su26.repository.AnhMinhChungTraHangRepository;
import com.example.datn_su26.repository.ChiTietTraHangRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.LichSuTraHangRepository;
import com.example.datn_su26.repository.YeuCauTraHangRepository;
import com.example.datn_su26.service.ThongBaoService;
import com.example.datn_su26.util.HoanTienOptions;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tra-cuu-tra-hang")
public class GuestReturnLookupController {
    private static final String SESSION_ORDER_ID = "guestReturnLookupOrderId";
    private static final int RETURN_DAYS = 15;
    private static final int MAX_EVIDENCE_IMAGES = 5;
    private static final List<String> REASONS = List.of("Sai size", "Sai màu", "Giao nhầm sản phẩm", "Sản phẩm bị lỗi", "Không đúng mô tả", "Không còn nhu cầu");
    private static final List<String> BANKS = List.of("Vietcombank", "VietinBank", "BIDV", "Agribank", "Sacombank", "Techcombank", "MB Bank", "ACB", "VPBank", "DongA Bank", "SHB", "HSBC", "Eximbank", "TPBank", "NCB", "MSB", "HDBank", "Nam A Bank", "OCB");

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final YeuCauTraHangRepository returnRepository;
    private final ChiTietTraHangRepository returnDetailRepository;
    private final AnhMinhChungTraHangRepository evidenceRepository;
    private final LichSuTraHangRepository historyRepository;
    private final ThongBaoService notificationService;
    private final Path evidenceDirectory;

    public GuestReturnLookupController(HoaDonRepository hoaDonRepository, HoaDonChiTietRepository hoaDonChiTietRepository,
            YeuCauTraHangRepository returnRepository, ChiTietTraHangRepository returnDetailRepository,
            AnhMinhChungTraHangRepository evidenceRepository, LichSuTraHangRepository historyRepository,
            ThongBaoService notificationService,
            @Value("${app.upload.return-evidence-dir:../uploads/tra-hang}") String returnEvidenceUploadDir) {
        this.hoaDonRepository = hoaDonRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.returnRepository = returnRepository;
        this.returnDetailRepository = returnDetailRepository;
        this.evidenceRepository = evidenceRepository;
        this.historyRepository = historyRepository;
        this.notificationService = notificationService;
        this.evidenceDirectory = Paths.get(returnEvidenceUploadDir).toAbsolutePath().normalize();
    }

    @GetMapping
    public String index() { return "khach-le/tra-cuu-tra-hang"; }

    @PostMapping("/tim-kiem")
    public String lookup(@RequestParam("maDonHang") String orderCode, @RequestParam("thongTinDatHang") String contact,
            HttpSession session, RedirectAttributes redirectAttributes) {
        Integer orderId = parseOrderId(orderCode);
        HoaDon order = orderId == null ? null : hoaDonRepository.findForGuestReturnLookup(orderId).orElse(null);
        if (!matchesOnlineOrder(order, contact)) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng phù hợp. Vui lòng kiểm tra lại mã đơn và email hoặc số điện thoại.");
            return "redirect:/tra-cuu-tra-hang";
        }
        session.setAttribute(SESSION_ORDER_ID, order.getId());
        return "redirect:/tra-cuu-tra-hang/don-hang";
    }

    @GetMapping("/don-hang")
    public String order(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        HoaDon order = sessionOrder(session);
        if (order == null) return lookupRequired(redirectAttributes);
        model.addAttribute("hoaDon", order);
        model.addAttribute("returnRequests", returnRepository.findByHoaDonOrderByIdDesc(order));
        // Khách có tài khoản tra cứu tại đây chỉ xem trạng thái; họ dùng luồng trả hàng
        // riêng trong danh sách đơn hàng của tài khoản.
        model.addAttribute("canReturn", order.isKhachLeMuaOnline() && validateReturn(order).isEmpty());
        return "khach-le/tra-cuu-don-hang";
    }

    @GetMapping("/don-hang/tra-hang")
    public String form(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        HoaDon order = sessionOrder(session);
        if (order == null) return lookupRequired(redirectAttributes);
        String validation = validateReturn(order);
        if (StringUtils.hasText(validation)) { redirectAttributes.addFlashAttribute("error", validation); return "redirect:/tra-cuu-tra-hang/don-hang"; }
        model.addAttribute("hoaDon", order);
        model.addAttribute("items", hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(order));
        model.addAttribute("reasons", REASONS);
        return "khach-le/tra-hang-form";
    }

    @PostMapping("/don-hang/tra-hang")
    @Transactional
    public String submit(@RequestParam("lyDo") String reason, @RequestParam(required = false) String ghiChu,
            @RequestParam(required = false) List<Integer> itemIds, @RequestParam(required = false) List<Integer> soLuongTra,
            @RequestParam(required = false) List<MultipartFile> minhChung, HttpSession session, RedirectAttributes redirectAttributes) {
        HoaDon order = sessionOrder(session);
        if (order == null) return lookupRequired(redirectAttributes);
        String validation = validateReturn(order);
        if (StringUtils.hasText(validation)) { redirectAttributes.addFlashAttribute("error", validation); return "redirect:/tra-cuu-tra-hang/don-hang"; }
        if (!REASONS.contains(reason)) { redirectAttributes.addFlashAttribute("error", "Vui lòng chọn lý do trả hàng hợp lệ."); return "redirect:/tra-cuu-tra-hang/don-hang/tra-hang"; }
        String evidenceValidation = validateEvidence(minhChung);
        if (StringUtils.hasText(evidenceValidation)) { redirectAttributes.addFlashAttribute("error", evidenceValidation); return "redirect:/tra-cuu-tra-hang/don-hang/tra-hang"; }
        List<HoaDonChiTiet> orderItems = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(order);
        List<ChiTietTraHang> returnItems = buildReturnItems(order, orderItems, itemIds, soLuongTra);
        if (returnItems.isEmpty()) { redirectAttributes.addFlashAttribute("error", "Vui lòng chọn ít nhất một sản phẩm cần trả."); return "redirect:/tra-cuu-tra-hang/don-hang/tra-hang"; }
        List<String> paths = saveEvidence(minhChung);
        if (paths.isEmpty()) { redirectAttributes.addFlashAttribute("error", "Không thể tải ảnh minh chứng. Vui lòng thử lại."); return "redirect:/tra-cuu-tra-hang/don-hang/tra-hang"; }
        YeuCauTraHang request = new YeuCauTraHang();
        request.setMaYeuCau("TH" + System.currentTimeMillis()); request.setHoaDon(order); request.setLyDo(reason); request.setGhiChu(ghiChu);
        request.setDuongDanMinhChung(paths.get(0)); request.setTrangThai(YeuCauTraHang.CHO_XAC_NHAN);
        request.setSoTienHoan(returnItems.stream().map(ChiTietTraHang::getSoTienHoan).reduce(BigDecimal.ZERO, BigDecimal::add));
        YeuCauTraHang saved = returnRepository.save(request);
        for (int index = 0; index < paths.size(); index++) { AnhMinhChungTraHang evidence = new AnhMinhChungTraHang(); evidence.setYeuCauTraHang(saved); evidence.setDuongDan(paths.get(index)); evidence.setThuTu(index + 1); evidenceRepository.save(evidence); }
        for (ChiTietTraHang item : returnItems) { item.setYeuCauTraHang(saved); returnDetailRepository.save(item); }
        addHistory(saved, YeuCauTraHang.CHO_XAC_NHAN, "Khách lẻ tạo yêu cầu trả hàng qua tra cứu đơn hàng.");
        notificationService.notifyAdmins("Yêu cầu trả hàng mới", "Khách lẻ gửi yêu cầu trả hàng cho đơn #" + order.getId() + ".", "/admin/tra-hang/" + saved.getId());
        return "redirect:/tra-cuu-tra-hang/yeu-cau/" + saved.getId();
    }

    @GetMapping("/yeu-cau/{id}")
    public String detail(@PathVariable Integer id, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        YeuCauTraHang item = sessionReturnRequest(id, session);
        if (item == null) return lookupRequired(redirectAttributes);
        model.addAttribute("item", item); model.addAttribute("details", returnDetailRepository.findByYeuCauTraHangOrderByIdAsc(item));
        model.addAttribute("histories", historyRepository.findByYeuCauTraHangOrderByIdAsc(item)); model.addAttribute("banks", BANKS);
        model.addAttribute("canChooseRefundMethod", !YeuCauTraHang.DA_HOAN_TIEN.equals(item.getTrangThai()) && !YeuCauTraHang.TU_CHOI.equals(item.getTrangThai()) && !YeuCauTraHang.DA_HUY.equals(item.getTrangThai()));
        return "khach-le/tra-hang-chi-tiet";
    }

    @PostMapping("/yeu-cau/{id}/hoan-tien")
    @Transactional
    public String refund(@PathVariable Integer id, @RequestParam String nganHangHoan, @RequestParam String soTaiKhoanHoan,
            @RequestParam String tenChuTaiKhoanHoan, HttpSession session, RedirectAttributes redirectAttributes) {
        YeuCauTraHang item = sessionReturnRequest(id, session);
        if (item == null) return lookupRequired(redirectAttributes);
        String bank = StringUtils.trimWhitespace(nganHangHoan), account = StringUtils.trimWhitespace(soTaiKhoanHoan), holder = normalizeAccountHolder(tenChuTaiKhoanHoan);
        if (!BANKS.contains(bank) || !StringUtils.hasText(account) || !StringUtils.hasText(holder) || holder == null) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn ngân hàng, nhập số tài khoản và tên chủ tài khoản chỉ gồm chữ cái.");
            return "redirect:/tra-cuu-tra-hang/yeu-cau/" + id;
        }
        item.setPhuongThucHoan(HoanTienOptions.BANK_ACCOUNT); item.setNganHangHoan(bank); item.setSoTaiKhoanHoan(account); item.setTenChuTaiKhoanHoan(holder);
        returnRepository.save(item); addHistory(item, item.getTrangThai(), "Khách lẻ đã chọn hoàn tiền qua " + bank + ".");
        redirectAttributes.addFlashAttribute("success", "Đã lưu thông tin tài khoản hoàn tiền.");
        return "redirect:/tra-cuu-tra-hang/yeu-cau/" + id;
    }

    private HoaDon sessionOrder(HttpSession session) { Object value = session.getAttribute(SESSION_ORDER_ID); return value instanceof Integer id ? hoaDonRepository.findForGuestReturnLookup(id).orElse(null) : null; }
    private YeuCauTraHang sessionReturnRequest(Integer id, HttpSession session) { HoaDon order = sessionOrder(session); if (order == null) return null; return returnRepository.findById(id).filter(item -> item.getHoaDon() != null && order.getId().equals(item.getHoaDon().getId())).orElse(null); }
    private boolean matchesOnlineOrder(HoaDon order, String contact) {
        if (order == null || !order.isMuaOnline() || !StringUtils.hasText(contact)) {
            return false;
        }

        String value = contact.trim();
        if (order.getNguoiDung() != null) {
            return value.equalsIgnoreCase(StringUtils.trimWhitespace(order.getNguoiDung().getEmail()))
                    || value.equals(StringUtils.trimWhitespace(order.getNguoiDung().getSoDienThoai()))
                    || value.equals(StringUtils.trimWhitespace(order.getSdtNguoiNhan()));
        }

        return value.equalsIgnoreCase(StringUtils.trimWhitespace(order.getEmailKhachLe()))
                || value.equals(StringUtils.trimWhitespace(order.getSdtKhachLe()))
                || value.equals(StringUtils.trimWhitespace(order.getSdtNguoiNhan()));
    }
    private Integer parseOrderId(String code) { if (!StringUtils.hasText(code)) return null; String digits = code.trim().replaceFirst("(?i)^HD", "").replaceFirst("(?i)^DON", ""); try { return Integer.valueOf(digits); } catch (NumberFormatException exception) { return null; } }
    private String lookupRequired(RedirectAttributes attributes) { attributes.addFlashAttribute("error", "Vui lòng tra cứu đơn hàng trước."); return "redirect:/tra-cuu-tra-hang"; }
    private String validateReturn(HoaDon order) { if (!"HOAN_THANH".equals(order.getTrangThaiDon())) return "Chỉ được trả hàng khi đơn đã giao thành công."; if (order.getNgayTao() != null && order.getNgayTao().plusDays(RETURN_DAYS).isBefore(LocalDateTime.now())) return "Đơn hàng đã quá thời hạn " + RETURN_DAYS + " ngày để trả hàng."; if (returnRepository.existsByHoaDonAndTrangThaiNot(order, YeuCauTraHang.DA_HUY)) return "Đơn hàng này đã có yêu cầu trả hàng trước đó."; return ""; }
    private List<ChiTietTraHang> buildReturnItems(HoaDon order, List<HoaDonChiTiet> items, List<Integer> ids, List<Integer> quantities) { List<ChiTietTraHang> result = new ArrayList<>(); if (ids == null || quantities == null) return result; BigDecimal rate = refundRate(order, items); for (int i = 0; i < ids.size(); i++) { Integer itemId = ids.get(i), quantity = i < quantities.size() ? quantities.get(i) : 0; if (quantity == null || quantity <= 0) continue; items.stream().filter(item -> item.getId().equals(itemId)).findFirst().ifPresent(item -> { int accepted = Math.min(quantity, item.getSoLuong() == null ? 0 : item.getSoLuong()); if (accepted > 0) { ChiTietTraHang detail = new ChiTietTraHang(); detail.setHoaDonChiTiet(item); detail.setSoLuong(accepted); BigDecimal line = (item.getGia() == null ? BigDecimal.ZERO : item.getGia()).multiply(BigDecimal.valueOf(accepted)); detail.setSoTienHoan(line.multiply(rate).setScale(0, RoundingMode.HALF_UP)); result.add(detail); } }); } return result; }
    private BigDecimal refundRate(HoaDon order, List<HoaDonChiTiet> items) { BigDecimal subtotal = items.stream().map(HoaDonChiTiet::getThanhTien).reduce(BigDecimal.ZERO, BigDecimal::add); if (subtotal.signum() <= 0) return BigDecimal.ONE; BigDecimal paid = (order.getTongTien() == null ? subtotal : order.getTongTien()).subtract(order.getPhiVanChuyen() == null ? BigDecimal.ZERO : order.getPhiVanChuyen()); return paid.max(BigDecimal.ZERO).min(subtotal).divide(subtotal, 10, RoundingMode.HALF_UP); }
    private String validateEvidence(List<MultipartFile> files) { List<MultipartFile> valid = files == null ? List.of() : files.stream().filter(file -> file != null && !file.isEmpty()).toList(); if (valid.isEmpty()) return "Vui lòng đính kèm ít nhất một ảnh minh chứng."; if (valid.size() > MAX_EVIDENCE_IMAGES) return "Mỗi yêu cầu chỉ được đính kèm tối đa " + MAX_EVIDENCE_IMAGES + " ảnh."; return valid.stream().allMatch(file -> StringUtils.hasText(file.getContentType()) && file.getContentType().toLowerCase().startsWith("image/")) ? "" : "Ảnh minh chứng phải là tệp hình ảnh."; }
    private List<String> saveEvidence(List<MultipartFile> files) { List<String> paths = new ArrayList<>(); for (MultipartFile file : files) { if (file == null || file.isEmpty()) continue; try { Files.createDirectories(evidenceDirectory); String original = file.getOriginalFilename() == null ? "minh-chung" : file.getOriginalFilename(); String name = UUID.randomUUID() + "-" + original.replaceAll("[^A-Za-z0-9._-]", "_"); file.transferTo(evidenceDirectory.resolve(name)); paths.add("/uploads/tra-hang/" + name); } catch (IOException exception) { return List.of(); } } return paths; }
    private String normalizeAccountHolder(String value) { String trimmed = StringUtils.trimWhitespace(value); if (!StringUtils.hasText(trimmed)) return trimmed; String result = Normalizer.normalize(trimmed, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace('Đ', 'D').replace('đ', 'd'); return result.matches("[A-Za-z\\s]+") ? result.replaceAll("\\s+", " ").trim().toUpperCase(Locale.ROOT) : null; }
    private void addHistory(YeuCauTraHang request, String status, String content) { LichSuTraHang history = new LichSuTraHang(); history.setYeuCauTraHang(request); history.setTrangThai(status); history.setNoiDung(content); historyRepository.save(history); }
}
