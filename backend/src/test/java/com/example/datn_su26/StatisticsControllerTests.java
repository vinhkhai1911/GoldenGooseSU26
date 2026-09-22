package com.example.datn_su26;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class StatisticsControllerTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void staffCanViewFilteredRevenueStatisticsAndExportExcel() throws Exception {
        mockMvc.perform(get("/admin/thong-ke")
                        .param("period", "THANG")
                        .param("thang", "2026-08")
                        .param("tuNgay", "2026-08-01")
                        .param("denNgay", "2026-08-31")
                        .param("showRangeChart", "true")
                        .with(user("staff@goldengoose.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/thong-ke/index"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Doanh thu theo ngày")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Sản phẩm sắp hết hàng")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("doanh số cao nhất trong 30 ngày gần nhất")));

        mockMvc.perform(get("/admin/thong-ke/xuat-excel")
                        .param("period", "NAM")
                        .param("nam", "2026")
                        .with(user("staff@goldengoose.com").roles("NHAN_VIEN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }
}
