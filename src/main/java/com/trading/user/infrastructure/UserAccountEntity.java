package com.trading.user.infrastructure;

import com.trading.user.domain.UserAccount;
import com.trading.shared.domain.Money;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA 实体 —— 用户账户表
 *
 * Entity 与 Domain 分离的原因：
 * 1. JPA 的 @Entity 要求无参构造 + 全部字段可写，
 *    而领域模型应该封装行为、尽量不可变
 * 2. Entity 可以按数据库优化设计（如这里用 BigDecimal+currency 而非 Money 对象）
 * 3. 领域模型变化时持久化层只需调整 toDomain/构造方法
 */
@Entity
@Table(name = "user_accounts")
public class UserAccountEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    /** 精度 19 位整数 + 2 位小数，满足绝大多数金额场景 */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    /** ISO 4217 货币代码，预留多币种扩展 */
    @Column(nullable = false, length = 3)
    private String currency;

    public UserAccountEntity() {}

    public UserAccountEntity(UserAccount domain) {
        this.id = domain.getId();
        this.name = domain.getName();
        this.balance = domain.getBalance().getAmount();
        this.currency = domain.getBalance().getCurrency().getCurrencyCode();
    }

    /** 恢复为领域对象 */
    public UserAccount toDomain() {
        return UserAccount.reconstruct(id, name, new Money(balance));
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
    public String getCurrency() { return currency; }
}
