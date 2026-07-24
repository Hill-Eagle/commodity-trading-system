package com.trading.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 根路径入口
 *
 * 访问 http://localhost:8080 时返回系统状态信息。
 * 不加这个映射的话，Spring 默认返回 404，
 * 而 GlobalExceptionHandler 的兜底 Exception 处理会误报为 500。
 */
@RestController
public class RootController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        return ResponseEntity.ok(Map.of(
                "service", "Commodity Trading System",
                "status", "running",
                "docs", "See README.md for API documentation"
        ));
    }
}
