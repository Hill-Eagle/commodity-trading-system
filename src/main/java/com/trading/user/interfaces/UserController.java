package com.trading.user.interfaces;

import com.trading.shared.domain.Money;
import com.trading.user.domain.UserAccount;
import com.trading.user.application.UserApplicationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * 用户 REST API
 *
 * 遵循 RESTful 设计：
 * POST   /api/users               — 创建用户
 * GET    /api/users/{userId}      — 查询用户
 * POST   /api/users/{userId}/deposit — 充值
 *
 * 为什么命名 deposit 而非 /api/users/{id}/balance：
 * 资源的行为用动词路径（deposit），而非把操作藏到 PUT balance 里。
 * 这样语义清晰，也符合 REST 的"资源 + 行为"风格。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserApplicationService userService;

    public UserController(UserApplicationService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserAccount user = userService.createUser(request.name());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("userId", user.getId(), "name", user.getName(), "balance", user.getBalance().getAmount()));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable UUID userId) {
        UserAccount user = userService.getUser(userId);
        return ResponseEntity.ok(Map.of("userId", user.getId(), "name", user.getName(), "balance", user.getBalance().getAmount()));
    }

    /** 充值：amount 必须为正数 */
    @PostMapping("/{userId}/deposit")
    public ResponseEntity<Map<String, Object>> deposit(
            @PathVariable UUID userId,
            @Valid @RequestBody DepositRequest request) {
        UserAccount user = userService.deposit(userId, new Money(request.amount()));
        return ResponseEntity.ok(Map.of("userId", user.getId(), "balance", user.getBalance().getAmount()));
    }

    /** 嵌套的 Request DTO：Java 16 record 自动生成构造器、getter、equals、toString */
    public record CreateUserRequest(@jakarta.validation.constraints.NotBlank String name) {}
    public record DepositRequest(@Positive BigDecimal amount) {}
}
