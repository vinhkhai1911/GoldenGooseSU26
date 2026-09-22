package com.example.datn_su26.repository;

import com.example.datn_su26.entity.ChatLieu;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatLieuRepository extends JpaRepository<ChatLieu, Integer> {

    List<ChatLieu> findAllByOrderByIdDesc();

    List<ChatLieu> findAllByTrangThaiTrueOrderByTenChatLieuAsc();

    List<ChatLieu> findByTenChatLieuContainingIgnoreCaseOrderByIdDesc(String tenChatLieu);

    Optional<ChatLieu> findFirstByTenChatLieuIgnoreCase(String tenChatLieu);

    boolean existsByTenChatLieuIgnoreCase(String tenChatLieu);

    boolean existsByTenChatLieuIgnoreCaseAndIdNot(String tenChatLieu, Integer id);
}
