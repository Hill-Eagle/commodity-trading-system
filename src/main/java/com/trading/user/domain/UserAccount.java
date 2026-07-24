package com.trading.user.domain;

import com.trading.shared.domain.AggregateRoot;
import com.trading.shared.domain.Money;
import com.trading.shared.exception.InsufficientBalanceException;

import java.util.UUID;

/**
 * 用户账户 —— User Bounded Context 的聚合根
 *
 * 每个用户有一个实名和一个预存余额（CNY）。
 * 核心行为：充值（deposit）和扣款（deduct）。
 *
 * 为什么 balance 不是 public setter 而是 deposit/deduct 方法：
 * 领域方法封装了业务校验（如余额不足检查），
 * 外部不能直接修改余额，必须经过业务规则的校验。
 */
public class UserAccount extends AggregateRoot<UUID> {

    private String name;
    private Money balance;

    protected UserAccount() {}

    public UserAccount(UUID id, String name) {
        super(id);
        this.name = name;
        // 新用户余额为零
        this.balance = Money.zero();
    }

    /**
     * 从持久化数据重建聚合（静态工厂方法）
     *
     * 为什么不用构造器：构造器从零创建（余额为 0），
     * 而 reconstruct 从已有数据恢复（如 H2 中读出的余额）。
     * 分离二者避免遗漏恢复已有数据的场景。
     */
    public static UserAccount reconstruct(UUID id, String name, Money balance) {
        UserAccount account = new UserAccount(id, name);
        account.balance = balance;
        return account;
    }

    public String getName() {
        return name;
    }

    public Money getBalance() {
        return balance;
    }

    /** 充值：增加余额。amount 必须为正数 */
    public void deposit(Money amount) {
        if (amount == null || amount.isZero()) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        this.balance = this.balance.add(amount);
    }

    /** 扣款：减少余额。余额不足时抛出 InsufficientBalanceException */
    public void deduct(Money amount) {
        if (!this.balance.isGreaterThanOrEqualTo(amount)) {
            throw new InsufficientBalanceException(
                    "Insufficient balance: required " + amount + ", available " + this.balance);
        }
        this.balance = this.balance.subtract(amount);
    }
}
