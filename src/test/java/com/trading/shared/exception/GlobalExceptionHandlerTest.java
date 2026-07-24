package com.trading.shared.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 全局异常处理器测试
 *
 * 直接调用 handler 的方法测试，不启动 Spring 上下文。
 * 验证每种异常对应的 HTTP 状态码和错误消息格式。
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    /** ResourceNotFoundException → 404 */
    @Test
    void shouldHandleNotFound() {
        ResponseEntity<Map<String, String>> resp = handler.handleNotFound(new ResourceNotFoundException("Not found"));
        assertEquals(404, resp.getStatusCode().value());
        assertEquals("Not found", resp.getBody().get("error"));
    }

    /** InsufficientBalanceException → 400 */
    @Test
    void shouldHandleInsufficientBalance() {
        ResponseEntity<Map<String, String>> resp = handler.handleInsufficientBalance(
                new InsufficientBalanceException("No funds"));
        assertEquals(400, resp.getStatusCode().value());
    }

    /** InsufficientInventoryException → 400 */
    @Test
    void shouldHandleInsufficientInventory() {
        ResponseEntity<Map<String, String>> resp = handler.handleInsufficientInventory(
                new InsufficientInventoryException("No stock"));
        assertEquals(400, resp.getStatusCode().value());
    }

    /** IllegalArgumentException → 400 */
    @Test
    void shouldHandleIllegalArgument() {
        ResponseEntity<Map<String, String>> resp = handler.handleIllegalArgument(
                new IllegalArgumentException("Bad input"));
        assertEquals(400, resp.getStatusCode().value());
    }

    /** 未预期的异常 → 500（兜底） */
    @Test
    void shouldHandleGeneral() {
        ResponseEntity<Map<String, String>> resp = handler.handleGeneral(
                new RuntimeException("Oops"),
                new org.springframework.mock.web.MockHttpServletRequest());
        assertEquals(500, resp.getStatusCode().value());
    }
}
