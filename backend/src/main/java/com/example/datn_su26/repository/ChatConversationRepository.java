package com.example.datn_su26.repository;

import com.example.datn_su26.entity.ChatConversation;
import com.example.datn_su26.entity.NguoiDung;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, Integer> {

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    List<ChatConversation> findAllByOrderByNgayCapNhatDescIdDesc();

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    List<ChatConversation> findAllByLoaiCuocChatOrderByNgayCapNhatDescIdDesc(String loaiCuocChat);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    List<ChatConversation> findAllByLoaiCuocChatAndNguoiDungIsNotNullOrderByNgayCapNhatDescIdDesc(
            String loaiCuocChat);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    @Query("""
            select conversation
            from ChatConversation conversation
            where conversation.loaiCuocChat = :loaiCuocChat
              and conversation.nguoiDung is not null
              and conversation.assignedAgent.id = :agentId
            order by conversation.ngayCapNhat desc, conversation.id desc
            """)
    List<ChatConversation> findAssignedForAgent(
            @Param("loaiCuocChat") String loaiCuocChat,
            @Param("agentId") Integer agentId);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    List<ChatConversation> findByLoaiCuocChatAndAssignedAgentOrderByNgayCapNhatDescIdDesc(
            String loaiCuocChat,
            NguoiDung assignedAgent);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    Optional<ChatConversation> findFirstByNguoiDungAndLoaiCuocChatOrderByIdDesc(
            NguoiDung nguoiDung,
            String loaiCuocChat);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    Optional<ChatConversation> findFirstByClientKeyAndLoaiCuocChatOrderByIdDesc(
            String clientKey,
            String loaiCuocChat);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    Optional<ChatConversation> findById(Integer id);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    Optional<ChatConversation> findByIdAndLoaiCuocChat(Integer id, String loaiCuocChat);

    @EntityGraph(attributePaths = {"nguoiDung", "assignedAgent"})
    Optional<ChatConversation> findByIdAndLoaiCuocChatAndNguoiDungIsNotNull(Integer id, String loaiCuocChat);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ChatConversation conversation
            set conversation.assignedAgent = :agent
            where conversation.id = :conversationId
              and conversation.loaiCuocChat = :loaiCuocChat
              and conversation.nguoiDung is not null
            """)
    int transferToAgent(
            @Param("conversationId") Integer conversationId,
            @Param("loaiCuocChat") String loaiCuocChat,
            @Param("agent") NguoiDung agent);
}
