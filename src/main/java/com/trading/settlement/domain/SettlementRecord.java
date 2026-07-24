package com.trading.settlement.domain;

import com.trading.shared.domain.Money;

import java.time.LocalDate;
import java.util.UUID;

/**
 * 结算记录 —— Settlement Bounded Context 的核心对象
 *
 * 结算（Settlement）是商家每日对账的操作：
 * 统计当天该商家所有已售商品的总价值（soldValue），
 * 与商家账户当前余额（merchantBalance）进行比对，
 * 两者一致则标记为 matched = true。
 *
 * 为什么需要结算：
 * 理论上每一步销售的余额变动都是准确记录在 transaction 中的，
 * 但为了防范 Bug、并发问题或数据不一致，定时对账是金融系统的标准做法。
 */
public class SettlementRecord {

    private final UUID id;
    private final UUID merchantId;
    private final LocalDate settlementDate;
    private final Money soldValue;       // 当天已售商品总价值
    private final Money merchantBalance; // 商家账户在结算时刻的余额
    private final boolean matched;       // soldValue == merchantBalance ?
    private final String notes;          // 备注说明

    public SettlementRecord(UUID id, UUID merchantId, LocalDate settlementDate,
                            Money soldValue, Money merchantBalance, boolean matched, String notes) {
        this.id = id;
        this.merchantId = merchantId;
        this.settlementDate = settlementDate;
        this.soldValue = soldValue;
        this.merchantBalance = merchantBalance;
        this.matched = matched;
        this.notes = notes;
    }

    public UUID getId() { return id; }
    public UUID getMerchantId() { return merchantId; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public Money getSoldValue() { return soldValue; }
    public Money getMerchantBalance() { return merchantBalance; }
    public boolean isMatched() { return matched; }
    public String getNotes() { return notes; }
}
