package com.example.datn_su26.repository;

import com.example.datn_su26.entity.ChatConversation;
import com.example.datn_su26.entity.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {

    List<ChatMessage> findByConversationOrderByIdAsc(ChatConversation conversation);

    long countByConversationAndNguoiGuiNotAndTrangThai(
            ChatConversation conversation,
            String nguoiGui,
            String trangThai);
}
