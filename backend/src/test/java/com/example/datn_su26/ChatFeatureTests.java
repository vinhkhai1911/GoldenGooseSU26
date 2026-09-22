package com.example.datn_su26;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.datn_su26.auth.SneakerUserDetails;
import com.example.datn_su26.entity.ChatConversation;
import com.example.datn_su26.entity.ChatMessage;
import com.example.datn_su26.entity.NguoiDung;
import com.example.datn_su26.entity.VaiTro;
import com.example.datn_su26.repository.ChatConversationRepository;
import com.example.datn_su26.repository.ChatMessageRepository;
import com.example.datn_su26.repository.NguoiDungRepository;
import com.example.datn_su26.repository.VaiTroRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class ChatFeatureTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ChatConversationRepository chatConversationRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private VaiTroRepository vaiTroRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        cleanData();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @AfterEach
    void tearDown() {
        cleanData();
    }

    @Test
    void chatbotAndAdminMessagesUseSeparateConversations() throws Exception {
        mockMvc.perform(get("/mua-hang/chatbot/goi-y")
                        .param("clientKey", "chat-feature-tab")
                        .param("message", "Giỏ hàng của tôi có gì?"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Giỏ hàng")));

        mockMvc.perform(get("/mua-hang/chatbot/goi-y")
                        .param("clientKey", "chat-feature-tab")
                        .param("message", "BOT_SECRET_RECOMMENDATION"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/mua-hang/chatbot/lich-su")
                        .param("clientKey", "chat-feature-tab"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CUSTOMER")))
                .andExpect(content().string(containsString("BOT")));

        assertThat(chatConversationRepository.findAllByLoaiCuocChatOrderByNgayCapNhatDescIdDesc(
                ChatConversation.BOT)).hasSize(1);
        assertThat(chatConversationRepository.findAllByLoaiCuocChatOrderByNgayCapNhatDescIdDesc(
                ChatConversation.ADMIN)).isEmpty();

        mockMvc.perform(get("/mua-hang/chatbot/admin/gui")
                        .param("clientKey", "chat-feature-tab")
                        .param("message", "Tôi là khách vãng lai cần admin hỗ trợ"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khách vãng lai")));

        assertThat(chatConversationRepository.findAllByLoaiCuocChatOrderByNgayCapNhatDescIdDesc(
                ChatConversation.ADMIN)).isEmpty();

        NguoiDung customer = findOrCreateCustomer();
        mockMvc.perform(get("/mua-hang/chatbot/admin/gui")
                        .param("clientKey", "chat-feature-tab")
                        .param("message", "Tôi cần admin hỗ trợ")
                        .with(user(new SneakerUserDetails(customer))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("admin")));

        Integer conversationId = chatConversationRepository.findAllByLoaiCuocChatOrderByNgayCapNhatDescIdDesc(
                ChatConversation.ADMIN).get(0).getId();
        assertThat(chatMessageRepository.findAll())
                .filteredOn(message -> conversationId.equals(message.getConversation().getId()))
                .filteredOn(message -> ChatMessage.CUSTOMER.equals(message.getNguoiGui()))
                .allMatch(message -> ChatMessage.SENT.equals(message.getTrangThai()));

        mockMvc.perform(get("/admin/chat")
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/chat/index"))
                .andExpect(content().string(containsString("Chat khách hàng")))
                .andExpect(content().string(containsString("/tin-nhan")))
                .andExpect(content().string(not(containsString("BOT_SECRET_RECOMMENDATION"))));

        mockMvc.perform(get("/admin/chat/{id}/tin-nhan", conversationId)
                        .with(user("admin@beesport.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("messages")))
                .andExpect(content().string(not(containsString("BOT_SECRET_RECOMMENDATION"))))
                .andExpect(content().string(containsString("CUSTOMER")))
                .andExpect(content().string(containsString("Đã xem")));

        assertThat(chatMessageRepository.findAll())
                .filteredOn(message -> conversationId.equals(message.getConversation().getId()))
                .filteredOn(message -> ChatMessage.CUSTOMER.equals(message.getNguoiGui()))
                .allMatch(message -> ChatMessage.SEEN.equals(message.getTrangThai()));
    }

    private NguoiDung findOrCreateCustomer() {
        return nguoiDungRepository.findByEmailIgnoreCase("chat-customer@example.com")
                .orElseGet(() -> {
                    VaiTro role = new VaiTro();
                    role.setTenVaiTro("KHACH_HANG");
                    role.setTrangThai(true);
                    VaiTro savedRole = vaiTroRepository.save(role);

                    NguoiDung customer = new NguoiDung();
                    customer.setVaiTro(savedRole);
                    customer.setHoTen("Khach chat");
                    customer.setEmail("chat-customer@example.com");
                    customer.setMatKhau("{noop}123456");
                    customer.setTrangThai(true);
                    return nguoiDungRepository.save(customer);
                });
    }

    private void cleanData() {
        chatMessageRepository.deleteAll();
        chatConversationRepository.deleteAll();
    }
}
