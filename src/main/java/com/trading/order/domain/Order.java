package com.trading.order.domain;

import com.trading.shared.domain.AggregateRoot;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 订单 —— Order Bounded Context 的聚合根
 *
 * 订单是下单操作的结果记录，所有字段不可变（final），
 * 因为订单生成后不应再被修改。
 *
 * 下单时，OrderApplicationService 协调 User、Merchant、Product 三个聚合根，
 * 订单本身只记录结果。为什么订单不和扣款/扣库存写在一起：
 * — 保持各聚合根的职责单一，订单只负责记录，不负责校验余额或库存
 */
public class Order extends AggregateRoot<UUID> {

    private final UUID userId;
    private final UUID merchantId;
    private final UUID productId;
    private final Sku sku;
    private final int quantity;
    private final Money unitPrice;
    private final Money totalAmount;
    private final OrderStatus status;
    private final LocalDateTime createdAt;

    public Order(UUID id, UUID userId, UUID merchantId, UUID productId,
                 Sku sku, int quantity, Money unitPrice, Money totalAmount,
                 OrderStatus status, LocalDateTime createdAt) {
        super(id);
        this.userId = userId;
        this.merchantId = merchantId;
        this.productId = productId;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getUserId() { return userId; }
    public UUID getMerchantId() { return merchantId; }
    public UUID getProductId() { return productId; }
    public Sku getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public Money getUnitPrice() { return unitPrice; }
    public Money getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
