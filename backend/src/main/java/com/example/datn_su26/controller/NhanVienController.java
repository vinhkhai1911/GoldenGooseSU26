package com.example.datn_su26.controller;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.NhanVienForm;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import com.example.datn_su26.service.ChatConversationService;
import com.example.datn_su26.service.DatabaseIdentityService;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NhanVienController {

    private static final String BASE_PATH = "/admin/nhan-vien";
    private static final String STAFF_ROLE = "NHAN_VIEN";
    private static final int PAGE_SIZE = 10;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final PasswordEncoder passwordEncoder;
    private final DatabaseIdentityService databaseIdentityService;
    private final ChatConversationService chatConversationService;

    public NhanVienController(
            NguoiDungRepository nguoiDungRepository,
            VaiTroRepository vaiTroRepository,
            PasswordEncoder passwordEncoder,
            DatabaseIdentityService databaseIdentityService,
            ChatConversationService chatConversationService) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.passwordEncoder = passwordEncoder;
        this.databaseIdentityService = databaseIdentityService;
        this.chatConversationService = chatConversationService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping("/nhan-vien")
    public String dashboard(
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Authentication authentication,
            Model model) {
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("staffDisplayName", resolveDisplayName(userDetails, authentication));
        model.addAttribute("staffEmail", resolveEmail(userDetails, authentication));
        return "nhan-vien/dashboard";
    }

    @GetMapping(BASE_PATH)
    public String index(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model) {
        VaiTro staffRole = findOrCreateStaffRole();
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<NguoiDung> nhanViens = StringUtils.hasText(trimmedKeyword)
                ? nguoiDungRepository.searchByVaiTroAndKeyword(staffRole, trimmedKeyword)
                : nguoiDungRepository.findByVaiTroOrderByIdDesc(staffRole);

        int totalItems = nhanViens.size();
        int totalPages = Math.max(1, (totalItems + PAGE_SIZE - 1) / PAGE_SIZE);
        int currentPage = Math.min(Math.max(page, 1), totalPages);
        int fromIndex = Math.min((currentPage - 1) * PAGE_SIZE, totalItems);
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);

        model.addAttribute("nhanViens", nhanViens.subList(fromIndex, toIndex));
        model.addAttribute("keyword", trimmedKeyword);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        return "admin/nhan-vien/index";
    }

    @GetMapping(BASE_PATH + "/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new NhanVienForm());
        }
        addFormAttributes(model, BASE_PATH + "/them", "Thêm nhân viên");
        return "admin/nhan-vien/form";
    }

    @PostMapping(BASE_PATH + "/them")
    public String create(
            @ModelAttribute("form") NhanVienForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        form.setId(null);
        normalizeForm(form);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/them", "Dữ liệu nhập không hợp lệ.");
        }

        String error = validate(form, null);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/them", error);
        }

        NguoiDung nhanVien = new NguoiDung();
        applyForm(nhanVien, form, true);
        nguoiDungRepository.save(nhanVien);
        redirectAttributes.addFlashAttribute("success", "Thêm nhân viên thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping(BASE_PATH + "/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        NguoiDung nhanVien = findStaff(id);
        if (nhanVien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy nhân viên.");
            return "redirect:" + BASE_PATH;
        }

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", toForm(nhanVien));
        }
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật nhân viên");
        return "admin/nhan-vien/form";
    }

    @PostMapping(BASE_PATH + "/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") NhanVienForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        NguoiDung nhanVien = findStaff(id);
        if (nhanVien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy nhân viên.");
            return "redirect:" + BASE_PATH;
        }

        form.setId(id);
        normalizeForm(form);
        if (bindingResult.hasErrors()) {
            return redirectWithFormError(
                    form,
                    redirectAttributes,
                    BASE_PATH + "/" + id + "/sua",
                    "Dữ liệu nhập không hợp lệ.");
        }

        String error = validate(form, id);
        if (error != null) {
            return redirectWithFormError(form, redirectAttributes, BASE_PATH + "/" + id + "/sua", error);
        }

        applyForm(nhanVien, form, false);
        nguoiDungRepository.save(nhanVien);
        redirectAttributes.addFlashAttribute("success", "Cập nhật nhân viên thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping(BASE_PATH + "/{id}/khoa")
    public String lock(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        return updateStatus(id, false, "Khóa tài khoản nhân viên thành công.", redirectAttributes);
    }

    @PostMapping(BASE_PATH + "/{id}/mo-khoa")
    public String unlock(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        return updateStatus(id, true, "Khôi phục tài khoản nhân viên thành công.", redirectAttributes);
    }

    @PostMapping(BASE_PATH + "/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        NguoiDung nhanVien = findStaff(id);
        if (nhanVien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy nhân viên.");
            return "redirect:" + BASE_PATH;
        }

        try {
            nguoiDungRepository.delete(nhanVien);
            databaseIdentityService.keepNextIdentityAfterDeletedId("nguoi_dung", "id_nguoi_dung", id);
            redirectAttributes.addFlashAttribute("success", "Xóa nhân viên thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Không thể xóa nhân viên vì đang có dữ liệu liên quan.");
        }
        return "redirect:" + BASE_PATH;
    }

    private String updateStatus(
            Integer id,
            boolean trangThai,
            String successMessage,
            RedirectAttributes redirectAttributes) {
        NguoiDung nhanVien = findStaff(id);
        if (nhanVien == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy nhân viên.");
            return "redirect:" + BASE_PATH;
        }

        nhanVien.setTrangThai(trangThai);
        nguoiDungRepository.save(nhanVien);
        if (!trangThai) {
            chatConversationService.reassignConversationsFromAgent(nhanVien);
        }
        redirectAttributes.addFlashAttribute("success", successMessage);
        return "redirect:" + BASE_PATH;
    }

    private void applyForm(NguoiDung nhanVien, NhanVienForm form, boolean createMode) {
        nhanVien.setVaiTro(findOrCreateStaffRole());
        nhanVien.setHoTen(form.getHoTen());
        nhanVien.setEmail(form.getEmail());
        nhanVien.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        if (createMode || StringUtils.hasText(form.getMatKhau())) {
            nhanVien.setMatKhau(passwordEncoder.encode(form.getMatKhau()));
        }
    }

    private NhanVienForm toForm(NguoiDung nhanVien) {
        NhanVienForm form = new NhanVienForm();
        form.setId(nhanVien.getId());
        form.setHoTen(nhanVien.getHoTen());
        form.setEmail(nhanVien.getEmail());
        form.setTrangThai(nhanVien.getTrangThai());
        return form;
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        model.addAttribute("formAction", formAction);
        model.addAttribute("pageTitle", pageTitle);
    }

    private String redirectWithFormError(
            NhanVienForm form,
            RedirectAttributes redirectAttributes,
            String redirectPath,
            String message) {
        form.setMatKhau(null);
        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("form", form);
        return "redirect:" + redirectPath;
    }

    private String validate(NhanVienForm form, Integer currentId) {
        if (!StringUtils.hasText(form.getHoTen())) {
            return "Họ tên nhân viên không được để trống.";
        }
        if (form.getHoTen().length() < 2 || form.getHoTen().length() > 150) {
            return "Họ tên nhân viên phải từ 2 đến 150 ký tự.";
        }
        if (!StringUtils.hasText(form.getEmail())) {
            return "Email nhân viên không được để trống.";
        }
        if (form.getEmail().length() > 150) {
            return "Email nhân viên không được vượt quá 150 ký tự.";
        }
        if (!EMAIL_PATTERN.matcher(form.getEmail()).matches()) {
            return "Email nhân viên không đúng định dạng.";
        }

        Optional<NguoiDung> existingEmail = nguoiDungRepository.findByEmailIgnoreCase(form.getEmail());
        if (existingEmail.isPresent() && !existingEmail.get().getId().equals(currentId)) {
            return "Email này đã được sử dụng.";
        }

        boolean createMode = currentId == null;
        if (createMode && !StringUtils.hasText(form.getMatKhau())) {
            return "Mật khẩu nhân viên không được để trống.";
        }
        if (StringUtils.hasText(form.getMatKhau())
                && (form.getMatKhau().length() < 6 || form.getMatKhau().length() > 50)) {
            return "Mật khẩu nhân viên phải từ 6 đến 50 ký tự.";
        }
        return null;
    }

    private void normalizeForm(NhanVienForm form) {
        form.setHoTen(StringUtils.trimWhitespace(form.getHoTen()));
        form.setEmail(normalizeEmail(form.getEmail()));
        form.setMatKhau(StringUtils.trimWhitespace(form.getMatKhau()));
        if (form.getTrangThai() == null) {
            form.setTrangThai(false);
        }
    }

    private NguoiDung findStaff(Integer id) {
        if (id == null) {
            return null;
        }
        return nguoiDungRepository.findById(id)
                .filter(nguoiDung -> nguoiDung.getVaiTro() != null
                        && STAFF_ROLE.equals(normalizeRole(nguoiDung.getVaiTro().getTenVaiTro())))
                .orElse(null);
    }

    private VaiTro findOrCreateStaffRole() {
        return vaiTroRepository.findAll().stream()
                .filter(vaiTro -> STAFF_ROLE.equals(normalizeRole(vaiTro.getTenVaiTro())))
                .findFirst()
                .map(vaiTro -> {
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                })
                .orElseGet(() -> {
                    VaiTro vaiTro = new VaiTro();
                    vaiTro.setTenVaiTro("NHÂN VIÊN");
                    vaiTro.setTrangThai(true);
                    return vaiTroRepository.save(vaiTro);
                });
    }

    private String normalizeEmail(String email) {
        String trimmedEmail = StringUtils.trimWhitespace(email);
        return trimmedEmail == null ? null : trimmedEmail.toLowerCase(Locale.ROOT);
    }

    private String resolveDisplayName(SneakerUserDetails userDetails, Authentication authentication) {
        if (userDetails != null && StringUtils.hasText(userDetails.getHoTen())) {
            return userDetails.getHoTen();
        }
        if (authentication != null && StringUtils.hasText(authentication.getName())) {
            return authentication.getName();
        }
        return "Nhân viên";
    }

    private String resolveEmail(SneakerUserDetails userDetails, Authentication authentication) {
        if (userDetails != null && StringUtils.hasText(userDetails.getUsername())) {
            return userDetails.getUsername();
        }
        if (authentication != null && StringUtils.hasText(authentication.getName())) {
            return authentication.getName();
        }
        return "nhanvien@beesport.com";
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

        if ("NHANVIEN".equals(compactRole) || "STAFF".equals(compactRole)) {
            return STAFF_ROLE;
        }
        return normalizedRole;
    }
}
