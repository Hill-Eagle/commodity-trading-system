package com.trading.order.infrastructure;

import com.trading.order.domain.Order;
import com.trading.order.domain.OrderStatus;
import com.trading.order.infrastructure.OrderEntity;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** OrderEntity 转换测试 */
class OrderEntityTest {

    @Test
    void shouldRoundTripToDomain() {
        Order original = new Order(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), new Sku("SKU-TEST"), 3, new Money(50), new Money(150),
                OrderStatus.COMPLETED, LocalDateTime.of(2026, 7, 23, 10, 0));

        OrderEntity entity = new OrderEntity(original);
        Order restored = entity.toDomain();

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getUserId(), restored.getUserId());
        assertEquals(original.getMerchantId(), restored.getMerchantId());
        assertEquals(original.getSku(), restored.getSku());
        assertEquals(original.getQuantity(), restored.getQuantity());
        assertEquals(original.getUnitPrice(), restored.getUnitPrice());
        assertEquals(original.getTotalAmount(), restored.getTotalAmount());
        assertEquals(original.getStatus(), restored.getStatus());
    }

    /** 覆盖无参构造 */
    @Test
    void shouldAccessEntityFields() {
        OrderEntity entity = new OrderEntity();
        assertNotNull(entity);
        assertNull(entity.getCurrency());
    }
}
