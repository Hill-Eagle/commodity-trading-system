package com.trading.merchant.infrastructure;

import com.trading.merchant.domain.Product;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** ProductEntity 转换测试 */
class ProductEntityTest {

    @Test
    void shouldRoundTripToDomain() {
        Product original = new Product(UUID.randomUUID(), UUID.randomUUID(),
                new Sku("PROD-SKU"), "Test Product", new Money(75), 20);

        ProductEntity entity = new ProductEntity(original);
        Product restored = entity.toDomain();

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getMerchantId(), restored.getMerchantId());
        assertEquals(original.getSku(), restored.getSku());
        assertEquals(original.getName(), restored.getName());
        assertEquals(original.getPrice(), restored.getPrice());
        assertEquals(original.getQuantity(), restored.getQuantity());
    }

    /** 覆盖无参构造和 setQuantity */
    @Test
    void shouldAccessAndMutateQuantity() {
        ProductEntity entity = new ProductEntity();
        entity.setQuantity(42);
        assertEquals(42, entity.getQuantity());
        assertNull(entity.getCurrency());
    }
}
