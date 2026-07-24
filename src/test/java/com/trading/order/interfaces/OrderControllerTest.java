package com.trading.order.interfaces;

import com.trading.order.application.OrderApplicationService;
import com.trading.order.domain.Order;
import com.trading.order.domain.OrderStatus;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * OrderController Web 层测试
 *
 * @WebMvcTest 仅加载 Controller，不启动完整上下文。
 * 验证下单和查询的 HTTP 接口格式。
 */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private OrderApplicationService orderService;

    @Test
    void shouldPlaceOrder() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID mid = UUID.randomUUID();
        UUID pid = UUID.randomUUID();
        Order order = new Order(orderId, userId, mid, pid, new Sku("SKU-001"), 2,
                new Money(100), new Money(200), OrderStatus.COMPLETED, LocalDateTime.now());

        when(orderService.placeOrder(eq(userId), eq("SKU-001"), eq(2))).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"" + userId + "\",\"sku\":\"SKU-001\",\"quantity\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(orderId.toString()))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldGetOrder() throws Exception {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                new Sku("S"), 1, new Money(50), new Money(50), OrderStatus.COMPLETED, LocalDateTime.now());

        when(orderService.getOrder(orderId)).thenReturn(order);

        mockMvc.perform(get("/api/orders/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId.toString()));
    }
}
