package com.trading.settlement.interfaces;

import com.trading.settlement.application.SettlementService;
import com.trading.settlement.domain.SettlementRecord;
import com.trading.shared.domain.Money;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * SettlementController Web 层测试
 *
 * 验证：
 * - 带 date 参数的结算请求
 * - 不带 date 参数的结算请求（默认当天）
 */
@WebMvcTest(SettlementController.class)
class SettlementControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private SettlementService settlementService;

    @Test
    void shouldRunSettlement() throws Exception {
        UUID mid = UUID.randomUUID();
        UUID sid = UUID.randomUUID();
        SettlementRecord record = new SettlementRecord(sid, mid, LocalDate.of(2026, 7, 23),
                new Money(500), new Money(500), true, "Balanced");

        when(settlementService.settleMerchant(eq(mid), eq(LocalDate.of(2026, 7, 23)))).thenReturn(record);

        mockMvc.perform(post("/api/settlements/run/{merchantId}", mid)
                        .param("date", "2026-07-23"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settlementId").value(sid.toString()))
                .andExpect(jsonPath("$.matched").value(true));
    }

    /** 不传 date 参数时使用 LocalDate.now()，由 any() 匹配 */
    @Test
    void shouldRunSettlementWithTodayDate() throws Exception {
        UUID mid = UUID.randomUUID();
        UUID sid = UUID.randomUUID();
        SettlementRecord record = new SettlementRecord(sid, mid, LocalDate.now(),
                new Money(0), new Money(0), true, "Balanced");

        when(settlementService.settleMerchant(eq(mid), any())).thenReturn(record);

        mockMvc.perform(post("/api/settlements/run/{merchantId}", mid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settlementId").value(sid.toString()));
    }
}
