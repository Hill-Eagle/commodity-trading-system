package com.trading.user.interfaces;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trading.shared.domain.Money;
import com.trading.user.application.UserApplicationService;
import com.trading.user.domain.UserAccount;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UserController 的 Web 层测试
 *
 * @WebMvcTest 只加载 Controller 和 MVC 基础设施，不加载数据库。
 * 通过 @MockBean 注入模拟的 ApplicationService，专注测试：
 * - URL 路由是否正确
 * - JSON 请求/响应格式
 * - HTTP 状态码
 * - 参数校验
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserApplicationService userService;

    @Autowired
    private ObjectMapper objectMapper;

    /** POST /api/users → 201 + userId + name */
    @Test
    void shouldCreateUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(userService.createUser("Alice")).thenReturn(new UserAccount(userId, "Alice"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    /** GET /api/users/{id} → 200 + user info */
    @Test
    void shouldGetUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(userService.getUser(userId)).thenReturn(new UserAccount(userId, "Bob"));

        mockMvc.perform(get("/api/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bob"));
    }

    /** POST /api/users/{id}/deposit → 200 + 更新后余额 */
    @Test
    void shouldDeposit() throws Exception {
        UUID userId = UUID.randomUUID();
        UserAccount account = new UserAccount(userId, "Charlie");
        account.deposit(new Money(500));
        when(userService.deposit(eq(userId), any())).thenReturn(account);

        mockMvc.perform(post("/api/users/{userId}/deposit", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":500}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500));
    }
}
