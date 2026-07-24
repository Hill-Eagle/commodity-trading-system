package com.trading.order.interfaces;

import com.trading.order.application.OrderApplicationService;
import com.trading.order.domain.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * 订单 REST API
 *
 * POST   /api/orders               — 下单
 * GET    /api/orders/{orderId}     — 查询订单
 *
 * 下单请求示例：
 * {"userId": "xxx", "sku": "MACBOOK-PRO", "quantity": 2}
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderApplicationService orderService;

    public OrderController(OrderApplicationService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        Order order = orderService.placeOrder(request.userId(), request.sku(), request.quantity());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "orderId", order.getId(),
                        "userId", order.getUserId(),
                        "merchantId", order.getMerchantId(),
                        "productId", order.getProductId(),
                        "sku", order.getSku().getValue(),
                        "quantity", order.getQuantity(),
                        "unitPrice", order.getUnitPrice().getAmount(),
                        "totalAmount", order.getTotalAmount().getAmount(),
                        "status", order.getStatus().name(),
                        "createdAt", order.getCreatedAt().toString()
                ));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable UUID orderId) {
        Order order = orderService.getOrder(orderId);
        return ResponseEntity.ok(Map.of(
                "orderId", order.getId(),
                "userId", order.getUserId(),
                "merchantId", order.getMerchantId(),
                "productId", order.getProductId(),
                "sku", order.getSku().getValue(),
                "quantity", order.getQuantity(),
                "unitPrice", order.getUnitPrice().getAmount(),
                "totalAmount", order.getTotalAmount().getAmount(),
                "status", order.getStatus().name(),
                "createdAt", order.getCreatedAt().toString()
        ));
    }

    /**
     * 下单请求体
     * userId 用 @NotNull 而非 @NotBlank（UUID 不是 String，@NotBlank 不适用）
     */
    public record PlaceOrderRequest(@jakarta.validation.constraints.NotNull UUID userId,
                                    @NotBlank String sku,
                                    @Min(1) int quantity) {}
}
