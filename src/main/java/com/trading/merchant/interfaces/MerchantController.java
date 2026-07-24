package com.trading.merchant.interfaces;

import com.trading.shared.domain.Money;
import com.trading.merchant.application.MerchantApplicationService;
import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.Product;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * 商家 REST API
 *
 * POST   /api/merchants                         — 商家注册
 * GET    /api/merchants/{merchantId}            — 查询商家
 * POST   /api/merchants/{merchantId}/products   — 添加商品
 * POST   /api/merchants/products/{productId}/stock — 补库存
 * GET    /api/merchants/products/{productId}    — 查询商品
 */
@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    private final MerchantApplicationService merchantService;

    public MerchantController(MerchantApplicationService merchantService) {
        this.merchantService = merchantService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createMerchant(@Valid @RequestBody CreateMerchantRequest request) {
        MerchantAccount merchant = merchantService.createMerchant(request.name());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("merchantId", merchant.getId(), "name", merchant.getName(),
                        "balance", merchant.getBalance().getAmount()));
    }

    @GetMapping("/{merchantId}")
    public ResponseEntity<Map<String, Object>> getMerchant(@PathVariable UUID merchantId) {
        MerchantAccount merchant = merchantService.getMerchant(merchantId);
        return ResponseEntity.ok(Map.of("merchantId", merchant.getId(), "name", merchant.getName(),
                "balance", merchant.getBalance().getAmount()));
    }

    @PostMapping("/{merchantId}/products")
    public ResponseEntity<Map<String, Object>> addProduct(
            @PathVariable UUID merchantId,
            @Valid @RequestBody AddProductRequest request) {
        Product product = merchantService.addProduct(merchantId, request.sku(), request.name(),
                new Money(request.price()), request.quantity());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("productId", product.getId(), "sku", product.getSku().getValue(),
                        "name", product.getName(), "price", product.getPrice().getAmount(),
                        "quantity", product.getQuantity(), "merchantId", product.getMerchantId()));
    }

    @PostMapping("/products/{productId}/stock")
    public ResponseEntity<Map<String, Object>> addStock(
            @PathVariable UUID productId,
            @Valid @RequestBody AddStockRequest request) {
        Product product = merchantService.addStock(productId, request.quantity());
        return ResponseEntity.ok(Map.of("productId", product.getId(), "sku", product.getSku().getValue(),
                "quantity", product.getQuantity()));
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<Map<String, Object>> getProduct(@PathVariable UUID productId) {
        Product product = merchantService.getProduct(productId);
        return ResponseEntity.ok(Map.of("productId", product.getId(), "sku", product.getSku().getValue(),
                "name", product.getName(), "price", product.getPrice().getAmount(),
                "quantity", product.getQuantity(), "merchantId", product.getMerchantId()));
    }

    public record CreateMerchantRequest(@NotBlank String name) {}
    public record AddProductRequest(@NotBlank String sku, @NotBlank String name,
                                    @Positive BigDecimal price, @PositiveOrZero int quantity) {}
    public record AddStockRequest(@Positive int quantity) {}
}
