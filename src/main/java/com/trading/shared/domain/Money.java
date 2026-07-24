package com.trading.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * 金额值对象（Value Object）
 *
 * 为什么用 BigDecimal 而不是 double/float：
 * 金融计算必须精确，double 的浮点误差（如 0.1+0.2=0.30000000000000004）
 * 会导致资产负债表不平，这在面试中是一个考查点。
 *
 * 为什么设计为不可变（final fields、每次运算返回新对象）：
 * 值对象本质是"值"而非"实体"，100 元就是 100 元，不会"变成"101 元。
 * 不可变可以安全共享，避免别名引用导致余额被意外修改。
 *
 * 默认货币 CNY，满足题目"只支持一种货币"的要求。
 */
public class Money {
    public static final Currency DEFAULT_CURRENCY = Currency.getInstance("CNY");

    private final BigDecimal amount;
    private final Currency currency;

    public Money(BigDecimal amount, Currency currency) {
        // 构造时统一截断到两位小数，消除数据库/运算可能带来的精度膨胀
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    public Money(BigDecimal amount) {
        this(amount, DEFAULT_CURRENCY);
    }

    public Money(double amount) {
        // 用 valueOf 而非 new BigDecimal(double)，避免二进制浮点误差
        this(BigDecimal.valueOf(amount), DEFAULT_CURRENCY);
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO, DEFAULT_CURRENCY);
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch: " + this.currency + " vs " + other.currency);
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch: " + this.currency + " vs " + other.currency);
        }
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public Money multiply(int quantity) {
        return new Money(this.amount.multiply(BigDecimal.valueOf(quantity)), this.currency);
    }

    public boolean isGreaterThanOrEqualTo(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
        // compareTo 而非 >=：BigDecimal 的 equals 会比较 scale，
        // 比如 100.00 和 100.0 的 equals 是 false。compareTo 只比较数值
        return this.amount.compareTo(other.amount) >= 0;
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        // compareTo 也是这里的设计要点：new Money(100) 和 new Money(100.00) 应当相等
        return amount.compareTo(money.amount) == 0 && Objects.equals(currency, money.currency);
    }

    @Override
    public int hashCode() {
        // stripTrailingZeros 保证 100 和 100.00 的 hashCode 一致
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return currency.getSymbol() + " " + amount.toPlainString();
    }
}
