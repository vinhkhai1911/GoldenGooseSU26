package com.example.datn_su26.controller;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.dto.ChatHistoryResponse;
import com.example.datn_su26.entity.ChatConversation;
import com.example.datn_su26.entity.ChatMessage;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.repository.ChatConversationRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.service.ChatConversationService;
import jakarta.servlet.http.HttpServletRequest;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping({"/admin/chat", "/nhan-vien/chat"})
public class AdminChatController {

    private final ChatConversationRepository chatConversationRepository;
    private final ChatConversationService chatConversationService;
    private final NguoiDungRepository nguoiDungRepository;

    public AdminChatController(
            ChatConversationRepository chatConversationRepository,
            ChatConversationService chatConversationService,
            NguoiDungRepository nguoiDungRepository) {
        this.chatConversationRepository = chatConversationRepository;
        this.chatConversationService = chatConversationService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @GetMapping
    public String index(
            @RequestParam(name = "conversationId", required = false) Integer conversationId,
            HttpServletRequest request,
            Authentication authentication,
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            Model model) {
        boolean adminView = adminView(authentication, userDetails);
        NguoiDung currentAgent = currentUser(userDetails).orElse(null);
        List<ChatConversation> conversations = visibleConversations(adminView, currentAgent);
        ChatConversation selectedConversation = conversationId == null
                ? conversations.stream().findFirst().orElse(null)
                : conversations.stream()
                        .filter(conversation -> conversationId.equals(conversation.getId()))
                        .findFirst()
                        .orElse(null);

        model.addAttribute("conversations", conversations);
        model.addAttribute("selectedConversation", selectedConversation);
        model.addAttribute("history", chatConversationService.history(selectedConversation, ChatMessage.ADMIN));
        model.addAttribute("staffMembers", adminView ? nguoiDungRepository.findActiveStaffMembers() : List.of());
        model.addAttribute("adminView", adminView);
        model.addAttribute("canReply", canReply(selectedConversation, currentAgent, adminView));
        model.addAttribute("assignedAgentName", assignedAgentName(selectedConversation));
        model.addAttribute("chatBasePath", chatBasePath(request));
        model.addAttribute("portalHomePath", staffView(request) ? "/nhan-vien" : "/admin");
        model.addAttribute("portalLabel", staffView(request) ? "Nhan vien" : "Admin");
        return "admin/chat/index";
    }

    @PostMapping("/{id}/gui")
    public String reply(
            @PathVariable Integer id,
            @RequestParam(name = "message", required = false) String message,
            HttpServletRequest request,
            Authentication authentication,
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        String chatBasePath = chatBasePath(request);
        boolean adminView = adminView(authentication, userDetails);
        NguoiDung currentAgent = currentUser(userDetails).orElse(null);
        ChatConversation conversation = findAdminConversation(id).orElse(null);
        if (conversation == null) {
            redirectAttributes.addFlashAttribute("error", "Khong tim thay cuoc chat.");
            return "redirect:" + chatBasePath;
        }
        if (!StringUtils.hasText(message)) {
            redirectAttributes.addFlashAttribute("error", "Vui long nhap noi dung phan hoi.");
            return "redirect:" + chatBasePath + "?conversationId=" + id;
        }
        if (!canReply(conversation, currentAgent, adminView)) {
            redirectAttributes.addFlashAttribute("error", "Ban khong co quyen gui tin nhan trong cuoc chat nay.");
            return "redirect:" + chatBasePath + "?conversationId=" + id;
        }
        chatConversationService.append(
                conversation,
                ChatMessage.ADMIN,
                senderDisplayName(currentAgent, adminView),
                message);
        redirectAttributes.addFlashAttribute("success", "Da gui phan hoi cho khach hang.");
        return "redirect:" + chatBasePath + "?conversationId=" + id;
    }

    @PostMapping("/{id}/chuyen")
    @Transactional
    public String transfer(
            @PathVariable Integer id,
            @RequestParam(name = "agentId", required = false) Integer agentId,
            HttpServletRequest request,
            Authentication authentication,
            @AuthenticationPrincipal SneakerUserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        String chatBasePath = chatBasePath(request);
        if (!adminView(authentication, userDetails)) {
            redirectAttributes.addFlashAttribute("error", "Chi admin moi duoc chuyen cuoc chat.");
            return "redirect:" + chatBasePath + "?conversationId=" + id;
        }
        NguoiDung agent = agentId == null ? null : nguoiDungRepository.findById(agentId).orElse(null);
        if (agent == null || !agent.isDangHoatDong() || !"NHAN_VIEN".equals(roleCode(agent))) {
            redirectAttributes.addFlashAttribute("error", "Nhan vien khong hop le.");
            return "redirect:" + chatBasePath + "?conversationId=" + id;
        }
        int updated = chatConversationRepository.transferToAgent(id, ChatConversation.ADMIN, agent);
        redirectAttributes.addFlashAttribute(updated == 1 ? "success" : "error",
                updated == 1 ? "Da chuyen cuoc chat sang nhan vien khac." : "Khong tim thay cuoc chat.");
        return "redirect:" + chatBasePath + "?conversationId=" + id;
    }

    @GetMapping("/{id}/tin-nhan")
    @ResponseBody
    public ChatHistoryResponse messages(
            @PathVariable Integer id,
            Authentication authentication,
            @AuthenticationPrincipal SneakerUserDetails userDetails) {
        boolean adminView = adminView(authentication, userDetails);
        NguoiDung currentAgent = currentUser(userDetails).orElse(null);
        ChatConversation conversation = findAdminConversation(id).orElse(null);
        if (!canView(conversation, currentAgent, adminView)) {
            return new ChatHistoryResponse(null, List.of());
        }
        return chatConversationService.history(conversation, ChatMessage.ADMIN);
    }

    @GetMapping("/moi-nhat")
    @ResponseBody
    public Map<String, Object> latestConversation(
            Authentication authentication,
            @AuthenticationPrincipal SneakerUserDetails userDetails) {
        boolean adminView = adminView(authentication, userDetails);
        NguoiDung currentAgent = currentUser(userDetails).orElse(null);
        return visibleConversations(adminView, currentAgent).stream()
                .findFirst()
                .map(conversation -> Map.<String, Object>of(
                        "conversationId", conversation.getId(),
                        "updatedAt", conversation.getNgayCapNhat()))
                .orElseGet(() -> Map.of("conversationId", ""));
    }

    @GetMapping("/cuoc-tro-chuyen")
    @ResponseBody
    public List<Map<String, Object>> conversations(
            Authentication authentication,
            @AuthenticationPrincipal SneakerUserDetails userDetails) {
        boolean adminView = adminView(authentication, userDetails);
        NguoiDung currentAgent = currentUser(userDetails).orElse(null);
        return visibleConversations(adminView, currentAgent).stream()
                .map(conversation -> Map.<String, Object>of(
                        "conversationId", conversation.getId(),
                        "customerName", customerName(conversation),
                        "customerEmail", customerEmail(conversation),
                        "assignedAgentName", assignedAgentName(conversation),
                        "unreadCount", chatConversationService.unreadCount(conversation, ChatMessage.ADMIN),
                        "updatedAt", conversation.getNgayCapNhat()))
                .toList();
    }

    private List<ChatConversation> visibleConversations(boolean adminView, NguoiDung currentAgent) {
        if (adminView) {
            return chatConversationRepository.findAllByLoaiCuocChatAndNguoiDungIsNotNullOrderByNgayCapNhatDescIdDesc(
                    ChatConversation.ADMIN);
        }
        if (currentAgent == null) {
            return List.of();
        }
        return chatConversationRepository.findAssignedForAgent(ChatConversation.ADMIN, currentAgent.getId());
    }

    private Optional<ChatConversation> findAdminConversation(Integer id) {
        return chatConversationRepository.findByIdAndLoaiCuocChatAndNguoiDungIsNotNull(id, ChatConversation.ADMIN);
    }

    private boolean canView(ChatConversation conversation, NguoiDung currentAgent, boolean adminView) {
        if (conversation == null) {
            return false;
        }
        if (adminView) {
            return true;
        }
        return sameUser(conversation.getAssignedAgent(), currentAgent);
    }

    private boolean canReply(ChatConversation conversation, NguoiDung currentAgent, boolean adminView) {
        if (conversation == null) {
            return false;
        }
        if (adminView) {
            return true;
        }
        return sameUser(conversation.getAssignedAgent(), currentAgent);
    }

    private boolean sameUser(NguoiDung left, NguoiDung right) {
        return left != null && right != null && left.getId() != null && left.getId().equals(right.getId());
    }

    private Optional<NguoiDung> currentUser(SneakerUserDetails userDetails) {
        if (userDetails == null || userDetails.getId() == null) {
            return Optional.empty();
        }
        return nguoiDungRepository.findById(userDetails.getId());
    }

    private boolean adminView(Authentication authentication, SneakerUserDetails userDetails) {
        if (userDetails != null && "ADMIN".equals(userDetails.getRoleCode())) {
            return true;
        }
        return hasAuthority(authentication, "ROLE_ADMIN");
    }

    private boolean hasAuthority(Authentication authentication, String authority) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority::equals);
    }

    private String customerName(ChatConversation conversation) {
        if (conversation.getNguoiDung() != null && StringUtils.hasText(conversation.getNguoiDung().getHoTen())) {
            return conversation.getNguoiDung().getHoTen();
        }
        return StringUtils.hasText(conversation.getTieuDe()) ? conversation.getTieuDe() : "Khach hang";
    }

    private String customerEmail(ChatConversation conversation) {
        if (conversation.getNguoiDung() != null && StringUtils.hasText(conversation.getNguoiDung().getEmail())) {
            return conversation.getNguoiDung().getEmail();
        }
        return "Khach vang lai";
    }

    private String assignedAgentName(ChatConversation conversation) {
        if (conversation == null || conversation.getAssignedAgent() == null) {
            return "Chua co nhan vien phu trach";
        }
        NguoiDung assignedAgent = conversation.getAssignedAgent();
        return StringUtils.hasText(assignedAgent.getHoTen()) ? assignedAgent.getHoTen() : assignedAgent.getEmail();
    }

    private String senderDisplayName(NguoiDung currentUser, boolean adminView) {
        if (currentUser != null && StringUtils.hasText(currentUser.getHoTen())) {
            return currentUser.getHoTen();
        }
        if (currentUser != null && StringUtils.hasText(currentUser.getEmail())) {
            return currentUser.getEmail();
        }
        return adminView ? "Admin" : "Nhan vien";
    }

    private String chatBasePath(HttpServletRequest request) {
        return staffView(request) ? "/nhan-vien/chat" : "/admin/chat";
    }

    private boolean staffView(HttpServletRequest request) {
        return request != null && request.getRequestURI().startsWith("/nhan-vien");
    }

    private String roleCode(NguoiDung nguoiDung) {
        if (nguoiDung == null || nguoiDung.getVaiTro() == null || nguoiDung.getVaiTro().getTenVaiTro() == null) {
            return "";
        }
        String normalizedRole = Normalizer.normalize(nguoiDung.getVaiTro().getTenVaiTro(), Normalizer.Form.NFD)
                .replace('\u0110', 'D')
                .replace('\u0111', 'd')
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String compactRole = normalizedRole.replace("_", "");
        return "NHANVIEN".equals(compactRole) ? "NHAN_VIEN" : normalizedRole;
    }
}
