package com.trading.shared.domain;

import java.util.Objects;

/**
 * SKU 值对象（Value Object）
 *
 * Stock Keeping Unit —— 商品库存单位，在系统中唯一标识一个商品。
 * 为什么封装成值对象而非直接传 String：
 * 1. 自动统一格式（大写+去空格），避免"A-001"与"a-001"被当成两个商品
 * 2. 防止 null/空字符串传到业务代码深处才爆炸
 * 3. 将来加校验规则只需改这一个地方
 */
public class Sku {
    private final String value;

    public Sku(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("SKU must not be null or blank");
        }
        // 统一转为大写并 trim，因为 SKU 通常不区分大小写
        this.value = value.trim().toUpperCase();
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sku sku = (Sku) o;
        return Objects.equals(value, sku.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
