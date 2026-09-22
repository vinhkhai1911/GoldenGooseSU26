package com.example.datn_su26.controller;

import com.example.datn_su26.auth.ShoppingClientContext;
import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.entity.AnhMinhChungTraHang;
import com.example.datn_su26.entity.ChiTietTraHang;
import com.example.datn_su26.entity.HoaDon;
import com.example.datn_su26.entity.HoaDonChiTiet;
import com.example.datn_su26.entity.LichSuTraHang;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.YeuCauTraHang;
import com.example.datn_su26.repository.ChiTietTraHangRepository;
import com.example.datn_su26.repository.AnhMinhChungTraHangRepository;
import com.example.datn_su26.repository.HoaDonChiTietRepository;
import com.example.datn_su26.repository.HoaDonRepository;
import com.example.datn_su26.repository.LichSuTraHangRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.YeuCauTraHangRepository;
import com.example.datn_su26.service.ThongBaoService;
import com.example.datn_su26.util.HoanTienOptions;
import jakarta.servlet.http.HttpServletRequest;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@RequestMapping("/khach-hang")
public class CustomerReturnController {

    private static final int RETURN_DAYS = 15;
    private static final int MAX_EVIDENCE_IMAGES = 5;
    private static final List<String> RETURN_REASONS = List.of(
            "Sai size",
            "Sai màu",
            "Giao nhầm sản phẩm",
            "Sản phẩm bị lỗi",
            "Không đúng mô tả",
            "Không còn nhu cầu");
    private static final List<String> BANKS = List.of(
            "Vietcombank", "VietinBank", "BIDV", "Agribank", "Sacombank", "Techcombank",
            "MB Bank", "ACB", "VPBank", "DongA Bank", "SHB", "HSBC", "Eximbank",
            "TPBank", "NCB", "MSB", "HDBank", "Nam A Bank", "OCB");

    private final HoaDonRepository hoaDonRepository;
    private final AnhMinhChungTraHangRepository anhMinhChungTraHangRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final YeuCauTraHangRepository yeuCauTraHangRepository;
    private final ChiTietTraHangRepository chiTietTraHangRepository;
    private final LichSuTraHangRepository lichSuTraHangRepository;
    private final ThongBaoService thongBaoService;
    private final Path returnEvidenceDir;

    public CustomerReturnController(
            HoaDonRepository hoaDonRepository,
            AnhMinhChungTraHangRepository anhMinhChungTraHangRepository,
            HoaDonChiTietRepository hoaDonChiTietRepository,
            NguoiDungRepository nguoiDungRepository,
            YeuCauTraHangRepository yeuCauTraHangRepository,
            ChiTietTraHangRepository chiTietTraHangRepository,
            LichSuTraHangRepository lichSuTraHangRepository,
            ThongBaoService thongBaoService,
            @Value("${app.upload.return-evidence-dir:../uploads/tra-hang}") String returnEvidenceUploadDir) {
        this.hoaDonRepository = hoaDonRepository;
        this.anhMinhChungTraHangRepository = anhMinhChungTraHangRepository;
        this.hoaDonChiTietRepository = hoaDonChiTietRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.yeuCauTraHangRepository = yeuCauTraHangRepository;
        this.chiTietTraHangRepository = chiTietTraHangRepository;
        this.lichSuTraHangRepository = lichSuTraHangRepository;
        this.thongBaoService = thongBaoService;
        this.returnEvidenceDir = Paths.get(returnEvidenceUploadDir).toAbsolutePath().normalize();
    }

    @GetMapping("/tra-hang")
    public String list(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        return redirect(request, "/khach-hang/don-hang?trangThai=tra-hang");
    }

    @GetMapping("/tra-hang/{id}")
    public String detail(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer id,
            @RequestParam(name = "in", defaultValue = "false") boolean autoPrint,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        YeuCauTraHang item = findReturnRequest(id, customer, request);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng của bạn.");
            return redirect(request, "/khach-hang/don-hang?trangThai=tra-hang");
        }
        model.addAttribute("item", item);
        model.addAttribute("evidenceImages", anhMinhChungTraHangRepository
                .findByYeuCauTraHangOrderByThuTuAscIdAsc(item));
        model.addAttribute("details", chiTietTraHangRepository.findByYeuCauTraHangOrderByIdAsc(item));
        model.addAttribute("histories", lichSuTraHangRepository.findByYeuCauTraHangOrderByIdAsc(item));
        model.addAttribute("banks", BANKS);
        model.addAttribute("canChooseRefundMethod",
                !YeuCauTraHang.DA_HOAN_TIEN.equals(item.getTrangThai())
                        && !YeuCauTraHang.TU_CHOI.equals(item.getTrangThai())
                        && !YeuCauTraHang.DA_HUY.equals(item.getTrangThai()));
        model.addAttribute("currentUser", customer);
        model.addAttribute("clientKey", ShoppingClientContext.resolveClientKey(request));
        model.addAttribute("autoPrint", autoPrint && YeuCauTraHang.DANG_GUI_HANG.equals(item.getTrangThai()));
        return "khach-hang/tra-hang-chi-tiet";
    }

    @PostMapping("/tra-hang/{id}/phuong-thuc-hoan")
    @Transactional
    public String updateRefundMethod(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer id,
            @RequestParam("phuongThucHoan") String phuongThucHoan,
            @RequestParam(name = "nganHangHoan", required = false) String nganHangHoan,
            @RequestParam(name = "soTaiKhoanHoan", required = false) String soTaiKhoanHoan,
            @RequestParam(name = "tenChuTaiKhoanHoan", required = false) String tenChuTaiKhoanHoan,
            HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        YeuCauTraHang item = findReturnRequest(id, customer, request);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng của bạn.");
            return redirect(request, "/khach-hang/don-hang?trangThai=tra-hang");
        }
        if (YeuCauTraHang.DA_HOAN_TIEN.equals(item.getTrangThai())
                || YeuCauTraHang.TU_CHOI.equals(item.getTrangThai())
                || YeuCauTraHang.DA_HUY.equals(item.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Yêu cầu này không còn có thể thay đổi phương thức hoàn tiền.");
            return redirect(request, "/khach-hang/tra-hang/" + id);
        }
        if (!HoanTienOptions.isValidMethod(phuongThucHoan)) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn phương thức hoàn tiền hợp lệ.");
            return redirect(request, "/khach-hang/tra-hang/" + id);
        }
        String normalizedAccountNumber = StringUtils.trimWhitespace(soTaiKhoanHoan);
        String normalizedAccountHolder = normalizeAccountHolder(tenChuTaiKhoanHoan);
        String normalizedBank = StringUtils.trimWhitespace(nganHangHoan);
        if (StringUtils.hasText(tenChuTaiKhoanHoan) && normalizedAccountHolder == null) {
            redirectAttributes.addFlashAttribute("error", "Tên chủ tài khoản chỉ được chứa chữ cái và khoảng trắng.");
            return redirect(request, "/khach-hang/tra-hang/" + id);
        }
        if (HoanTienOptions.BANK_ACCOUNT.equals(phuongThucHoan)
                && (!BANKS.contains(normalizedBank) || !StringUtils.hasText(normalizedAccountNumber) || !StringUtils.hasText(normalizedAccountHolder))) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn ngân hàng, nhập số tài khoản và tên chủ tài khoản.");
            return redirect(request, "/khach-hang/tra-hang/" + id);
        }
        if (normalizedAccountNumber != null && normalizedAccountNumber.length() > 50
                || normalizedAccountHolder != null && normalizedAccountHolder.length() > 150) {
            redirectAttributes.addFlashAttribute("error", "Thông tin tài khoản ngân hàng không đúng độ dài cho phép.");
            return redirect(request, "/khach-hang/tra-hang/" + id);
        }
        item.setPhuongThucHoan(phuongThucHoan);
        item.setNganHangHoan(HoanTienOptions.BANK_ACCOUNT.equals(phuongThucHoan) ? normalizedBank : null);
        item.setSoTaiKhoanHoan(HoanTienOptions.BANK_ACCOUNT.equals(phuongThucHoan) ? normalizedAccountNumber : null);
        item.setTenChuTaiKhoanHoan(HoanTienOptions.BANK_ACCOUNT.equals(phuongThucHoan) ? normalizedAccountHolder : null);
        yeuCauTraHangRepository.save(item);
        addHistory(item, item.getTrangThai(), "Khách hàng đã chọn hoàn tiền qua " + normalizedBank + ".");
        return redirect(request, "/khach-hang/tra-hang/" + id + "/hoan-tien-thanh-cong");
    }

    private String normalizeAccountHolder(String accountHolder) {
        String value = StringUtils.trimWhitespace(accountHolder);
        if (!StringUtils.hasText(value)) {
            return value;
        }
        String withoutAccents = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('Đ', 'D')
                .replace('đ', 'd');
        if (!withoutAccents.matches("[A-Za-z\\s]+")) {
            return null;
        }
        return withoutAccents.replaceAll("\\s+", " ").trim().toUpperCase(Locale.ROOT);
    }

    @GetMapping("/tra-hang/{id}/hoan-tien-thanh-cong")
    public String refundMethodSuccess(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer id,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        YeuCauTraHang item = findReturnRequest(id, findCustomer(userDetails), request);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng của bạn.");
            return redirect(request, "/khach-hang/don-hang?trangThai=tra-hang");
        }
        model.addAttribute("item", item);
        model.addAttribute("clientKey", ShoppingClientContext.resolveClientKey(request));
        return "khach-hang/hoan-tien-thanh-cong";
    }

    @PostMapping("/tra-hang/{id}/huy")
    @Transactional
    public String cancel(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer id,
            HttpServletRequest request,
        RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        YeuCauTraHang item = findReturnRequest(id, customer, request);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu trả hàng của bạn.");
            return redirect(request, "/khach-hang/don-hang?trangThai=tra-hang");
        }
        if (!YeuCauTraHang.CHO_XAC_NHAN.equals(item.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Chỉ có thể hủy khi yêu cầu còn chờ xác nhận.");
            return redirect(request, "/khach-hang/tra-hang/" + id);
        }
        item.setTrangThai(YeuCauTraHang.DA_HUY);
        yeuCauTraHangRepository.save(item);
        addHistory(item, YeuCauTraHang.DA_HUY, "Khách hàng đã hủy yêu cầu trả hàng.");
        redirectAttributes.addFlashAttribute("success", "Đã hủy yêu cầu trả hàng.");
        return redirect(request, "/khach-hang/tra-hang/" + id);
    }

    @GetMapping("/don-hang/{idHoaDon}/tra-hang")
    public String form(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idHoaDon,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        HoaDon hoaDon = findOrder(idHoaDon, customer, request);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng của bạn.");
            return redirect(request, "/khach-hang/don-hang");
        }
        String validation = validateReturnCondition(hoaDon);
        if (StringUtils.hasText(validation)) {
            redirectAttributes.addFlashAttribute("error", validation);
            return redirect(request, "/khach-hang/don-hang/" + idHoaDon);
        }
        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("items", hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon));
        model.addAttribute("reasons", RETURN_REASONS);
        model.addAttribute("clientKey", ShoppingClientContext.resolveClientKey(request));
        return "khach-hang/tra-hang-form";
    }

    @PostMapping("/don-hang/{idHoaDon}/tra-hang")
    @Transactional
    public String submit(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            @PathVariable Integer idHoaDon,
            @RequestParam("lyDo") String lyDo,
            @RequestParam(name = "ghiChu", required = false) String ghiChu,
            @RequestParam(name = "itemIds", required = false) List<Integer> itemIds,
            @RequestParam(name = "soLuongTra", required = false) List<Integer> soLuongTra,
            @RequestParam(name = "minhChung", required = false) List<MultipartFile> minhChung,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        NguoiDung customer = findCustomer(userDetails);
        HoaDon hoaDon = findOrder(idHoaDon, customer, request);
        if (hoaDon == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng của bạn.");
            return redirect(request, "/khach-hang/don-hang");
        }
        String validation = validateReturnCondition(hoaDon);
        if (StringUtils.hasText(validation)) {
            redirectAttributes.addFlashAttribute("error", validation);
            return redirect(request, "/khach-hang/don-hang/" + idHoaDon);
        }
        if (!RETURN_REASONS.contains(lyDo)) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn lý do trả hàng hợp lệ.");
            return redirect(request, "/khach-hang/don-hang/" + idHoaDon + "/tra-hang");
        }

        String evidenceValidation = validateEvidence(minhChung);
        if (StringUtils.hasText(evidenceValidation)) {
            redirectAttributes.addFlashAttribute("error", evidenceValidation);
            return redirect(request, "/khach-hang/don-hang/" + idHoaDon + "/tra-hang");
        }

        List<HoaDonChiTiet> orderItems = hoaDonChiTietRepository.findByHoaDonOrderByIdDesc(hoaDon);
        List<ChiTietTraHang> returnItems = buildReturnItems(hoaDon, orderItems, itemIds, soLuongTra);
        if (returnItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn ít nhất một sản phẩm cần trả.");
            return redirect(request, "/khach-hang/don-hang/" + idHoaDon + "/tra-hang");
        }

        List<String> evidencePaths = saveEvidence(minhChung);
        if (evidencePaths.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Không thể tải ảnh minh chứng. Vui lòng thử lại.");
            return redirect(request, "/khach-hang/don-hang/" + idHoaDon + "/tra-hang");
        }

        YeuCauTraHang requestEntity = new YeuCauTraHang();
        requestEntity.setMaYeuCau("TH" + System.currentTimeMillis());
        requestEntity.setHoaDon(hoaDon);
        requestEntity.setNguoiDung(customer);
        requestEntity.setLyDo(lyDo);
        requestEntity.setGhiChu(ghiChu);
        requestEntity.setDuongDanMinhChung(evidencePaths.get(0));
        requestEntity.setTrangThai(YeuCauTraHang.CHO_XAC_NHAN);
        requestEntity.setSoTienHoan(returnItems.stream()
                .map(ChiTietTraHang::getSoTienHoan)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        YeuCauTraHang saved = yeuCauTraHangRepository.save(requestEntity);

        for (int index = 0; index < evidencePaths.size(); index++) {
            AnhMinhChungTraHang evidenceImage = new AnhMinhChungTraHang();
            evidenceImage.setYeuCauTraHang(saved);
            evidenceImage.setDuongDan(evidencePaths.get(index));
            evidenceImage.setThuTu(index + 1);
            anhMinhChungTraHangRepository.save(evidenceImage);
        }

        returnItems.forEach(item -> {
            item.setYeuCauTraHang(saved);
            chiTietTraHangRepository.save(item);
        });
        addHistory(saved, YeuCauTraHang.CHO_XAC_NHAN, "Khách hàng tạo yêu cầu trả hàng.");
        thongBaoService.notifyAdmins(
                "Yêu cầu trả hàng mới",
                "Khách gửi yêu cầu trả hàng cho đơn #" + hoaDon.getId() + ".",
                "/admin/tra-hang/" + saved.getId());
        redirectAttributes.addFlashAttribute("success", "Đã gửi yêu cầu trả hàng. Bạn có thể theo dõi trạng thái tại đây.");
        return redirect(request, "/khach-hang/don-hang?trangThai=tra-hang");
    }

    private NguoiDung findCustomer(SneakerUserDetails userDetails) {
        return userDetails == null ? null : nguoiDungRepository.findById(userDetails.getId()).orElse(null);
    }

    private HoaDon findOrder(Integer idHoaDon, NguoiDung customer, HttpServletRequest request) {
        if (customer != null) {
            return hoaDonRepository.findByIdAndNguoiDung(idHoaDon, customer).orElse(null);
        }
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);
        return hoaDonRepository.findByIdAndClientKeyKhachLe(idHoaDon, clientKey).orElse(null);
    }

    private YeuCauTraHang findReturnRequest(Integer id, NguoiDung customer, HttpServletRequest request) {
        if (customer != null) {
            return yeuCauTraHangRepository.findByIdAndNguoiDung(id, customer).orElse(null);
        }
        String clientKey = ShoppingClientContext.resolveOrCreateClientKey(request);
        return yeuCauTraHangRepository.findByIdAndHoaDon_ClientKeyKhachLe(id, clientKey).orElse(null);
    }

    private String validateReturnCondition(HoaDon hoaDon) {
        if (!"HOAN_THANH".equals(hoaDon.getTrangThaiDon())) {
            return "Chỉ được trả hàng khi đơn đã giao thành công.";
        }
        if (hoaDon.getNgayTao() != null && hoaDon.getNgayTao().plusDays(RETURN_DAYS).isBefore(LocalDateTime.now())) {
            return "Đơn hàng đã quá thời hạn " + RETURN_DAYS + " ngày để trả hàng.";
        }
        if (yeuCauTraHangRepository.existsByHoaDonAndTrangThaiNot(hoaDon, YeuCauTraHang.DA_HUY)) {
            return "Đơn hàng này đã có yêu cầu trả hàng trước đó.";
        }
        return "";
    }

    private List<ChiTietTraHang> buildReturnItems(
            HoaDon hoaDon,
            List<HoaDonChiTiet> orderItems,
            List<Integer> itemIds,
            List<Integer> quantities) {
        List<ChiTietTraHang> result = new ArrayList<>();
        if (itemIds == null || quantities == null) {
            return result;
        }
        BigDecimal refundRate = calculateRefundRate(hoaDon, orderItems);
        for (int i = 0; i < itemIds.size(); i++) {
            Integer itemId = itemIds.get(i);
            Integer quantity = i < quantities.size() ? quantities.get(i) : 0;
            if (quantity == null || quantity <= 0) {
                continue;
            }
            orderItems.stream()
                    .filter(item -> item.getId().equals(itemId))
                    .findFirst()
                    .ifPresent(item -> {
                        int acceptedQuantity = Math.min(quantity, item.getSoLuong() == null ? 0 : item.getSoLuong());
                        if (acceptedQuantity <= 0) {
                            return;
                        }
                        ChiTietTraHang returnItem = new ChiTietTraHang();
                        returnItem.setHoaDonChiTiet(item);
                        returnItem.setSoLuong(acceptedQuantity);
                        BigDecimal lineAmount = (item.getGia() == null ? BigDecimal.ZERO : item.getGia())
                                .multiply(BigDecimal.valueOf(acceptedQuantity));
                        returnItem.setSoTienHoan(lineAmount.multiply(refundRate).setScale(0, RoundingMode.HALF_UP));
                        result.add(returnItem);
                    });
        }
        return result;
    }

    private BigDecimal calculateRefundRate(HoaDon hoaDon, List<HoaDonChiTiet> orderItems) {
        BigDecimal subtotal = orderItems == null
                ? BigDecimal.ZERO
                : orderItems.stream()
                        .map(HoaDonChiTiet::getThanhTien)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }

        BigDecimal shippingFee = hoaDon == null || hoaDon.getPhiVanChuyen() == null
                ? BigDecimal.ZERO
                : hoaDon.getPhiVanChuyen();
        BigDecimal paidProductAmount = hoaDon == null || hoaDon.getTongTien() == null
                ? subtotal
                : hoaDon.getTongTien().subtract(shippingFee);
        if (paidProductAmount.compareTo(BigDecimal.ZERO) < 0) {
            paidProductAmount = BigDecimal.ZERO;
        }
        if (paidProductAmount.compareTo(subtotal) > 0) {
            paidProductAmount = subtotal;
        }
        return paidProductAmount.divide(subtotal, 10, RoundingMode.HALF_UP);
    }

    private String saveEvidence(MultipartFile file) {
        try {
            String originalName = file.getOriginalFilename() == null ? "minh-chung" : file.getOriginalFilename();
            String safeName = UUID.randomUUID() + "-" + originalName.replaceAll("[^A-Za-z0-9._-]", "_");
            Files.createDirectories(returnEvidenceDir);
            Path target = returnEvidenceDir.resolve(safeName);
            file.transferTo(target);
            return "/uploads/tra-hang/" + safeName;
        } catch (IOException exception) {
            return null;
        }
    }

    private List<String> saveEvidence(List<MultipartFile> files) {
        List<String> evidencePaths = new ArrayList<>();
        if (files == null) {
            return evidencePaths;
        }
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            String evidencePath = saveEvidence(file);
            if (!StringUtils.hasText(evidencePath)) {
                return List.of();
            }
            evidencePaths.add(evidencePath);
        }
        return evidencePaths;
    }

    private String validateEvidence(List<MultipartFile> files) {
        List<MultipartFile> evidenceFiles = files == null ? List.of() : files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();
        if (evidenceFiles.isEmpty()) {
            return "Vui lòng đính kèm ít nhất một ảnh minh chứng trước khi gửi yêu cầu trả hàng.";
        }
        if (evidenceFiles.size() > MAX_EVIDENCE_IMAGES) {
            return "Mỗi yêu cầu trả hàng chỉ được đính kèm tối đa " + MAX_EVIDENCE_IMAGES + " ảnh minh chứng.";
        }
        for (MultipartFile file : evidenceFiles) {
            String contentType = file.getContentType();
            if (!StringUtils.hasText(contentType) || !contentType.toLowerCase().startsWith("image/")) {
                return "Ảnh minh chứng phải là tệp hình ảnh.";
            }
        }
        return "";
    }

    private void addHistory(YeuCauTraHang request, String status, String content) {
        LichSuTraHang history = new LichSuTraHang();
        history.setYeuCauTraHang(request);
        history.setTrangThai(status);
        history.setNoiDung(content);
        lichSuTraHangRepository.save(history);
    }

    private String redirect(HttpServletRequest request, String path) {
        return "redirect:" + ShoppingClientContext.appendClientKey(request, path);
    }
}
