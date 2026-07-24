package com.trading.merchant.domain;

import com.trading.shared.domain.AggregateRoot;
import com.trading.shared.domain.Money;

import java.util.UUID;

/**
 * 商家账户 —— Merchant Bounded Context 的聚合根之一
 *
 * 每个商家有一个实名和一个收款余额。
 * 当用户下单购买该商家的商品时，系统调用 credit() 增加商家余额。
 * 核心行为：收款（credit）。
 */
public class MerchantAccount extends AggregateRoot<UUID> {

    private String name;
    private Money balance;

    protected MerchantAccount() {}

    public MerchantAccount(UUID id, String name) {
        super(id);
        this.name = name;
        this.balance = Money.zero();
    }

    /** 从持久化恢复 */
    public static MerchantAccount reconstruct(UUID id, String name, Money balance) {
        MerchantAccount account = new MerchantAccount(id, name);
        account.balance = balance;
        return account;
    }

    public String getName() { return name; }
    public Money getBalance() { return balance; }

    /** 收款：订单完成后，商家余额增加对应的销售金额 */
    public void credit(Money amount) {
        this.balance = this.balance.add(amount);
    }
}
