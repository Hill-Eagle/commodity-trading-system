package com.trading.shared.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SKU 值对象测试
 *
 * 验证：自动转大写、去空格、null/空值拒绝、大小写不敏感 equals
 */
class SkuTest {

    /** 小写输入应自动转为大写 */
    @Test
    void shouldCreateSku() {
        Sku sku = new Sku("abc-123");
        assertEquals("ABC-123", sku.getValue());
    }

    /** 带前后空格的输入应自动 trim */
    @Test
    void shouldTrimAndUpperSku() {
        Sku sku = new Sku("  abc-123  ");
        assertEquals("ABC-123", sku.getValue());
    }

    /** null、空串、空白串都应被拒绝 */
    @Test
    void shouldRejectBlankSku() {
        assertThrows(IllegalArgumentException.class, () -> new Sku(""));
        assertThrows(IllegalArgumentException.class, () -> new Sku(null));
        assertThrows(IllegalArgumentException.class, () -> new Sku("   "));
    }

    /** "ABC" 与 "abc" 应视为同一个 SKU */
    @Test
    void shouldBeEqualForSameValue() {
        assertEquals(new Sku("ABC"), new Sku("abc"));
    }
}
