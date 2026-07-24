package com.trading.merchant.domain;

import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import com.trading.shared.exception.InsufficientInventoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Product 领域对象测试 */
class ProductTest {

    private UUID merchantId;
    private Product product;

    @BeforeEach
    void setUp() {
        merchantId = UUID.randomUUID();
        product = new Product(UUID.randomUUID(), merchantId, new Sku("SKU-001"), "Test Product", new Money(50), 10);
    }

    /** 补库存后数量增加 */
    @Test
    void shouldCreateProduct() {
        product.addStock(5);
        assertEquals(15, product.getQuantity());
    }

    /** 负数补库存应被拒绝 */
    @Test
    void shouldThrowOnNegativeStockAdd() {
        assertThrows(IllegalArgumentException.class, () -> product.addStock(-1));
    }

    /** 扣库存后数量减少 */
    @Test
    void shouldDecreaseStock() {
        product.decreaseStock(3);
        assertEquals(7, product.getQuantity());
    }

    /** 超量扣库存应抛 InsufficientInventoryException */
    @Test
    void shouldThrowOnInsufficientStock() {
        assertThrows(InsufficientInventoryException.class, () -> product.decreaseStock(20));
    }

    /** 扣 0 件应被拒绝 */
    @Test
    void shouldThrowOnZeroDecrease() {
        assertThrows(IllegalArgumentException.class, () -> product.decreaseStock(0));
    }

    /** 构造后字段值正确 */
    @Test
    void shouldReturnCorrectValues() {
        assertEquals("SKU-001", product.getSku().getValue());
        assertEquals("Test Product", product.getName());
        assertEquals(new Money(50), product.getPrice());
        assertEquals(merchantId, product.getMerchantId());
    }

    /** reconstruct 应正确还原商品 */
    @Test
    void shouldReconstruct() {
        UUID pid = UUID.randomUUID();
        Product p = Product.reconstruct(pid, merchantId, new Sku("SKU-002"), "Reconstructed", new Money(99), 7);
        assertEquals(7, p.getQuantity());
        assertEquals("SKU-002", p.getSku().getValue());
    }
}
