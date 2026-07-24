package com.trading.shared.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Money 值对象测试
 *
 * 验证金额运算的正确性，重点覆盖：
 * - 默认货币 CNY
 * - 加减乘运算
 * - 跨币种操作拒绝
 * - 精度截断（2位小数）
 * - equals 用 compareTo 而非数值相等（BigDecimal 100.00 和 100.0 的 equals 是 false）
 */
class MoneyTest {

    @Test
    void shouldCreateMoneyWithDefaultCurrency() {
        Money money = new Money(BigDecimal.valueOf(100));
        assertEquals(Currency.getInstance("CNY"), money.getCurrency());
        assertEquals(BigDecimal.valueOf(100.00).setScale(2), money.getAmount());
    }

    @Test
    void shouldAddMoney() {
        Money a = new Money(100);
        Money b = new Money(50);
        assertEquals(new Money(150), a.add(b));
    }

    @Test
    void shouldSubtractMoney() {
        Money a = new Money(100);
        Money b = new Money(30);
        assertEquals(new Money(70), a.subtract(b));
    }

    @Test
    void shouldMultiplyMoney() {
        Money a = new Money(10.50);
        assertEquals(new Money(31.50), a.multiply(3));
    }

    /** 验证 compareTo 而非 equals 的数值比较语义 */
    @Test
    void shouldCompareMoney() {
        Money a = new Money(100);
        Money b = new Money(50);
        Money c = new Money(100);
        assertTrue(a.isGreaterThanOrEqualTo(b));
        assertTrue(a.isGreaterThanOrEqualTo(c));
        assertFalse(b.isGreaterThanOrEqualTo(a));
    }

    @Test
    void shouldReturnZero() {
        assertTrue(Money.zero().isZero());
        assertFalse(new Money(1).isZero());
    }

    /** 跨币种加减应抛异常 —— 防止不同币种混算导致资损 */
    @Test
    void shouldThrowOnCurrencyMismatch() {
        Money cny = new Money(100);
        Money usd = new Money(BigDecimal.valueOf(100), Currency.getInstance("USD"));
        assertThrows(IllegalArgumentException.class, () -> cny.add(usd));
        assertThrows(IllegalArgumentException.class, () -> cny.subtract(usd));
    }

    /** 构造时自动截断到两位小数，10.3456 → 10.35 */
    @Test
    void shouldRoundToTwoDecimals() {
        Money m = new Money(BigDecimal.valueOf(10.3456));
        assertEquals(BigDecimal.valueOf(10.35).setScale(2), m.getAmount());
    }
}
