package com.trading.order.domain;

import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Order 领域对象测试
 *
 * Order 是不可变的纯数据对象，测试重点在构造和 equals（基于 ID 比较）
 */
class OrderTest {

    /** 所有构造参数应正确保存 */
    @Test
    void shouldCreateOrderWithCompletedStatus() {
        UUID userId = UUID.randomUUID();
        UUID merchantId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Sku sku = new Sku("SKU-001");
        Money unitPrice = new Money(25);
        Money total = new Money(50);
        LocalDateTime now = LocalDateTime.now();

        Order order = new Order(UUID.randomUUID(), userId, merchantId, productId,
                sku, 2, unitPrice, total, OrderStatus.COMPLETED, now);

        assertEquals(userId, order.getUserId());
        assertEquals(merchantId, order.getMerchantId());
        assertEquals(productId, order.getProductId());
        assertEquals(sku, order.getSku());
        assertEquals(2, order.getQuantity());
        assertEquals(unitPrice, order.getUnitPrice());
        assertEquals(total, order.getTotalAmount());
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(now, order.getCreatedAt());
    }

    /**
     * 验证 Order 的 equals 只比较 ID（继承自 AggregateRoot）
     * 两个不同订单即使字段全不同，只要 ID 相同就视为相等
     */
    @Test
    void twoOrdersWithSameIdShouldBeEqual() {
        UUID id = UUID.randomUUID();
        Order o1 = new Order(id, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), new Sku("A"), 1, new Money(10), new Money(10), OrderStatus.COMPLETED, LocalDateTime.now());
        Order o2 = new Order(id, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), new Sku("B"), 2, new Money(20), new Money(40), OrderStatus.FAILED, LocalDateTime.now());
        assertEquals(o1, o2);
    }
}
