package com.trading.merchant.infrastructure;

import com.trading.merchant.domain.MerchantAccount;
import com.trading.shared.domain.Money;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA 实体 —— 商家账户表
 */
@Entity
@Table(name = "merchant_accounts")
public class MerchantAccountEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false, length = 3)
    private String currency;

    public MerchantAccountEntity() {}

    public MerchantAccountEntity(MerchantAccount domain) {
        this.id = domain.getId();
        this.name = domain.getName();
        this.balance = domain.getBalance().getAmount();
        this.currency = domain.getBalance().getCurrency().getCurrencyCode();
    }

    public MerchantAccount toDomain() {
        return MerchantAccount.reconstruct(id, name, new Money(balance));
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
    public String getCurrency() { return currency; }
}
