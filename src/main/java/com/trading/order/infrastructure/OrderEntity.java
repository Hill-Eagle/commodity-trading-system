package com.trading.order.infrastructure;

import com.trading.order.domain.Order;
import com.trading.order.domain.OrderStatus;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA 实体 —— 订单表
 */
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private UUID merchantId;

    @Column(nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public OrderEntity() {}

    public OrderEntity(Order order) {
        this.id = order.getId();
        this.userId = order.getUserId();
        this.merchantId = order.getMerchantId();
        this.productId = order.getProductId();
        this.sku = order.getSku().getValue();
        this.quantity = order.getQuantity();
        this.unitPrice = order.getUnitPrice().getAmount();
        this.totalAmount = order.getTotalAmount().getAmount();
        this.currency = order.getTotalAmount().getCurrency().getCurrencyCode();
        this.status = order.getStatus();
        this.createdAt = order.getCreatedAt();
    }

    public Order toDomain() {
        return new Order(id, userId, merchantId, productId, new Sku(sku), quantity,
                new Money(unitPrice), new Money(totalAmount), status, createdAt);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getMerchantId() { return merchantId; }
    public UUID getProductId() { return productId; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
