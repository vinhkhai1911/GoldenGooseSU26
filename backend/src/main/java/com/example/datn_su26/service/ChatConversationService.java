package com.example.datn_su26.service;

import com.example.datn_su26.dto.ChatHistoryResponse;
import com.example.datn_su26.dto.ChatMessageView;
import com.example.datn_su26.entity.ChatConversation;
import com.example.datn_su26.entity.ChatMessage;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.repository.ChatConversationRepository;
import com.example.datn_su26.repository.ChatMessageRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ChatConversationService {

    private final ChatConversationRepository chatConversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public ChatConversationService(
            ChatConversationRepository chatConversationRepository,
            ChatMessageRepository chatMessageRepository,
            NguoiDungRepository nguoiDungRepository) {
        this.chatConversationRepository = chatConversationRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Transactional
    public ChatConversation getOrCreateConversation(NguoiDung customer, String clientKey, String conversationType) {
        String safeConversationType = normalizeConversationType(conversationType);
        if (customer != null) {
            return findConversation(customer, clientKey, safeConversationType)
                    .orElseGet(() -> createConversation(customer, clientKey, safeConversationType));
        }
        if (StringUtils.hasText(clientKey)) {
            return findConversation(customer, clientKey, safeConversationType)
                    .orElseGet(() -> createConversation(null, clientKey, safeConversationType));
        }
        return createConversation(null, null, safeConversationType);
    }

    public Optional<ChatConversation> findConversation(NguoiDung customer, String clientKey, String conversationType) {
        String safeConversationType = normalizeConversationType(conversationType);
        if (customer != null) {
            return chatConversationRepository.findFirstByNguoiDungAndLoaiCuocChatOrderByIdDesc(
                    customer,
                    safeConversationType);
        }
        if (StringUtils.hasText(clientKey)) {
            return chatConversationRepository.findFirstByClientKeyAndLoaiCuocChatOrderByIdDesc(
                    clientKey,
                    safeConversationType);
        }
        return Optional.empty();
    }

    @Transactional
    public ChatMessage append(ChatConversation conversation, String sender, String content) {
        return append(conversation, sender, null, content);
    }

    @Transactional
    public ChatMessage append(ChatConversation conversation, String sender, String senderDisplayName, String content) {
        ChatMessage message = new ChatMessage();
        message.setConversation(conversation);
        message.setNguoiGui(sender);
        message.setTenNguoiGui(limitSenderDisplayName(senderDisplayName));
        message.setNoiDung(limit(content));
        ChatMessage savedMessage = chatMessageRepository.save(message);
        conversation.setNgayCapNhat(LocalDateTime.now());
        chatConversationRepository.save(conversation);
        return savedMessage;
    }

    public ChatHistoryResponse history(ChatConversation conversation) {
        return history(conversation, null);
    }

    @Transactional
    public ChatHistoryResponse history(ChatConversation conversation, String viewerSender) {
        if (conversation == null) {
            return new ChatHistoryResponse(null, List.of());
        }
        if (StringUtils.hasText(viewerSender)) {
            markMessagesSeenByViewer(conversation, viewerSender);
        }
        return new ChatHistoryResponse(
                conversation.getId(),
                chatMessageRepository.findByConversationOrderByIdAsc(conversation).stream()
                        .map(this::toView)
                        .toList());
    }

    public ChatMessageView toView(ChatMessage message) {
        return new ChatMessageView(
                message.getId(),
                message.getNguoiGui(),
                displayName(message),
                message.getNoiDung(),
                message.getNgayGui(),
                normalizeStatus(message.getTrangThai()),
                statusLabel(message.getTrangThai()));
    }

    public long unreadCount(ChatConversation conversation, String viewerSender) {
        if (conversation == null || !StringUtils.hasText(viewerSender)) {
            return 0;
        }
        return chatMessageRepository.countByConversationAndNguoiGuiNotAndTrangThai(
                conversation,
                viewerSender,
                ChatMessage.SENT);
    }

    private void markMessagesSeenByViewer(ChatConversation conversation, String viewerSender) {
        List<ChatMessage> messages = chatMessageRepository.findByConversationOrderByIdAsc(conversation);
        List<ChatMessage> changedMessages = messages.stream()
                .filter(message -> !viewerSender.equals(message.getNguoiGui()))
                .filter(message -> !ChatMessage.SEEN.equals(message.getTrangThai()))
                .peek(message -> message.setTrangThai(ChatMessage.SEEN))
                .toList();
        if (!changedMessages.isEmpty()) {
            chatMessageRepository.saveAll(changedMessages);
        }
    }

    private String normalizeStatus(String status) {
        return ChatMessage.SEEN.equals(status) ? ChatMessage.SEEN : ChatMessage.SENT;
    }

    private String statusLabel(String status) {
        return ChatMessage.SEEN.equals(status) ? "Đã xem" : "Đã gửi";
    }

    private ChatConversation createConversation(NguoiDung customer, String clientKey, String conversationType) {
        ChatConversation conversation = new ChatConversation();
        conversation.setNguoiDung(customer);
        conversation.setClientKey(clientKey);
        conversation.setTieuDe(buildTitle(customer, conversationType));
        conversation.setLoaiCuocChat(conversationType);
        return chatConversationRepository.save(conversation);
    }

    @Transactional
    public ChatConversation assignToAvailableAgent(ChatConversation conversation) {
        return assignToAvailableAgent(conversation, null);
    }

    @Transactional
    public ChatConversation assignToAvailableAgent(ChatConversation conversation, Integer excludedAgentId) {
        if (conversation == null || !ChatConversation.ADMIN.equals(conversation.getLoaiCuocChat())) {
            return conversation;
        }
        if (isActiveStaff(conversation.getAssignedAgent())
                && !sameId(conversation.getAssignedAgent().getId(), excludedAgentId)) {
            return conversation;
        }
        NguoiDung nextAgent = nguoiDungRepository.findActiveStaffMembers().stream()
                .filter(agent -> !sameId(agent.getId(), excludedAgentId))
                .findFirst()
                .orElse(null);
        conversation.setAssignedAgent(nextAgent);
        return chatConversationRepository.save(conversation);
    }

    @Transactional
    public int reassignConversationsFromAgent(NguoiDung disabledAgent) {
        if (disabledAgent == null || disabledAgent.getId() == null) {
            return 0;
        }
        List<ChatConversation> conversations =
                chatConversationRepository.findByLoaiCuocChatAndAssignedAgentOrderByNgayCapNhatDescIdDesc(
                        ChatConversation.ADMIN,
                        disabledAgent);
        conversations.forEach(conversation -> assignToAvailableAgent(conversation, disabledAgent.getId()));
        return conversations.size();
    }

    private String buildTitle(NguoiDung customer, String conversationType) {
        String customerName = customer != null && StringUtils.hasText(customer.getHoTen())
                ? customer.getHoTen()
                : "Khách vãng lai";
        return ChatConversation.ADMIN.equals(conversationType)
                ? customerName
                : customerName + " - Chatbot";
    }

    private String normalizeConversationType(String conversationType) {
        return ChatConversation.ADMIN.equals(conversationType)
                ? ChatConversation.ADMIN
                : ChatConversation.BOT;
    }

    private boolean isActiveStaff(NguoiDung agent) {
        return agent != null && agent.isDangHoatDong();
    }

    private boolean sameId(Integer left, Integer right) {
        return left != null && right != null && left.equals(right);
    }

    private String displayName(ChatMessage message) {
        String sender = message.getNguoiGui();
        if (ChatMessage.CUSTOMER.equals(sender)) {
            return "Khách hàng";
        }
        if (ChatMessage.BOT.equals(sender)) {
            return "Chatbot";
        }
        if (ChatMessage.ADMIN.equals(sender)) {
            if (StringUtils.hasText(message.getTenNguoiGui())) {
                return message.getTenNguoiGui();
            }
            NguoiDung assignedAgent = message.getConversation() == null
                    ? null
                    : message.getConversation().getAssignedAgent();
            if (assignedAgent != null) {
                return StringUtils.hasText(assignedAgent.getHoTen())
                        ? assignedAgent.getHoTen()
                        : assignedAgent.getEmail();
            }
            return "Admin";
        }
        return sender;
    }

    private String limit(String content) {
        String cleanContent = StringUtils.trimWhitespace(content);
        if (!StringUtils.hasText(cleanContent)) {
            return "";
        }
        return cleanContent.length() > 1000 ? cleanContent.substring(0, 1000) : cleanContent;
    }

    private String limitSenderDisplayName(String value) {
        String cleanValue = StringUtils.trimWhitespace(value);
        if (!StringUtils.hasText(cleanValue)) {
            return null;
        }
        return cleanValue.length() > 150 ? cleanValue.substring(0, 150) : cleanValue;
    }
}
