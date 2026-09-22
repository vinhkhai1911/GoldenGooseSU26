package com.example.datn_su26.controller;

import com.example.datn_su26.dto.ThuocTinhForm;
import com.example.datn_su26.dto.ThuocTinhItemView;
import com.example.datn_su26.entity.ChatLieu;
import com.example.datn_su26.repository.ChatLieuRepository;
import com.example.datn_su26.service.DatabaseIdentityService;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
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
@RequestMapping("/admin/chat-lieu")
public class ChatLieuController {

    private static final String BASE_PATH = "/admin/chat-lieu";

    private final ChatLieuRepository chatLieuRepository;
    private final DatabaseIdentityService databaseIdentityService;

    public ChatLieuController(ChatLieuRepository chatLieuRepository, DatabaseIdentityService databaseIdentityService) {
        this.chatLieuRepository = chatLieuRepository;
        this.databaseIdentityService = databaseIdentityService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    @GetMapping
    public String index(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        String trimmedKeyword = StringUtils.trimWhitespace(keyword);
        List<ThuocTinhItemView> items = (StringUtils.hasText(trimmedKeyword)
                ? chatLieuRepository.findByTenChatLieuContainingIgnoreCaseOrderByIdDesc(trimmedKeyword)
                : chatLieuRepository.findAllByOrderByIdDesc())
                .stream()
                .map(chatLieu -> new ThuocTinhItemView(
                        chatLieu.getId(), chatLieu.getTenChatLieu(), chatLieu.getTrangThai()))
                .toList();
        addListAttributes(model, items, trimmedKeyword);
        return "admin/thuoc-tinh/index";
    }

    @GetMapping("/them")
    public String createForm(Model model) {
        if (!model.containsAttribute("form")) {
            ThuocTinhForm form = new ThuocTinhForm();
            form.setTrangThai(true);
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/them", "Thêm chất liệu");
        return "admin/thuoc-tinh/form";
    }

    @PostMapping("/them")
    public String create(@ModelAttribute("form") ThuocTinhForm form, RedirectAttributes redirectAttributes) {
        form.setId(null);
        String error = validate(form, null);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/them";
        }

        ChatLieu chatLieu = new ChatLieu();
        chatLieu.setTenChatLieu(form.getTen().trim());
        chatLieu.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        chatLieuRepository.save(chatLieu);
        redirectAttributes.addFlashAttribute("success", "Thêm chất liệu thành công.");
        return "redirect:" + BASE_PATH;
    }

    @GetMapping("/{id}/sua")
    public String updateForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        ChatLieu chatLieu = chatLieuRepository.findById(id).orElse(null);
        if (chatLieu == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chất liệu.");
            return "redirect:" + BASE_PATH;
        }
        if (!model.containsAttribute("form")) {
            ThuocTinhForm form = new ThuocTinhForm();
            form.setId(chatLieu.getId());
            form.setTen(chatLieu.getTenChatLieu());
            form.setTrangThai(chatLieu.getTrangThai());
            model.addAttribute("form", form);
        }
        addFormAttributes(model, BASE_PATH + "/" + id + "/sua", "Cập nhật chất liệu");
        return "admin/thuoc-tinh/form";
    }

    @PostMapping("/{id}/sua")
    public String update(
            @PathVariable Integer id,
            @ModelAttribute("form") ThuocTinhForm form,
            RedirectAttributes redirectAttributes) {
        ChatLieu chatLieu = chatLieuRepository.findById(id).orElse(null);
        if (chatLieu == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chất liệu.");
            return "redirect:" + BASE_PATH;
        }
        String error = validate(form, id);
        if (error != null) {
            form.setId(id);
            redirectAttributes.addFlashAttribute("error", error);
            redirectAttributes.addFlashAttribute("form", form);
            return "redirect:" + BASE_PATH + "/" + id + "/sua";
        }
        chatLieu.setTenChatLieu(form.getTen().trim());
        chatLieu.setTrangThai(Boolean.TRUE.equals(form.getTrangThai()));
        chatLieuRepository.save(chatLieu);
        redirectAttributes.addFlashAttribute("success", "Cập nhật chất liệu thành công.");
        return "redirect:" + BASE_PATH;
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        ChatLieu chatLieu = chatLieuRepository.findById(id).orElse(null);
        if (chatLieu == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy chất liệu.");
            return "redirect:" + BASE_PATH;
        }
        try {
            chatLieuRepository.delete(chatLieu);
            databaseIdentityService.keepNextIdentityAfterDeletedId("chat_lieu", "id_chat_lieu", id);
            redirectAttributes.addFlashAttribute("success", "Xóa chất liệu thành công.");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", "Không thể xóa chất liệu vì đang có sản phẩm sử dụng.");
        }
        return "redirect:" + BASE_PATH;
    }

    private void addListAttributes(Model model, List<ThuocTinhItemView> items, String keyword) {
        model.addAttribute("items", items);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Quản lý chất liệu");
        model.addAttribute("entityName", "chất liệu");
        model.addAttribute("nameLabel", "Tên chất liệu");
        model.addAttribute("placeholder", "Ví dụ: Da thật, Vải canvas, Da lộn");
        model.addAttribute("basePath", BASE_PATH);
    }

    private void addFormAttributes(Model model, String formAction, String pageTitle) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("entityName", "chất liệu");
        model.addAttribute("nameLabel", "Tên chất liệu");
        model.addAttribute("placeholder", "Ví dụ: Da thật, Vải canvas, Da lộn");
        model.addAttribute("basePath", BASE_PATH);
        model.addAttribute("formAction", formAction);
    }

    private String validate(ThuocTinhForm form, Integer currentId) {
        String ten = StringUtils.trimWhitespace(form.getTen());
        if (!StringUtils.hasText(ten)) {
            return "Tên chất liệu không được để trống.";
        }
        if (ten.length() > 150) {
            return "Tên chất liệu không được vượt quá 150 ký tự.";
        }
        boolean duplicated = currentId == null
                ? chatLieuRepository.existsByTenChatLieuIgnoreCase(ten)
                : chatLieuRepository.existsByTenChatLieuIgnoreCaseAndIdNot(ten, currentId);
        return duplicated ? "Tên chất liệu đã tồn tại." : null;
    }
}
