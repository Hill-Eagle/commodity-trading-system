package com.trading.settlement.infrastructure;

import com.trading.settlement.domain.SettlementRecord;
import com.trading.shared.domain.Money;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * JPA 实体 —— 结算记录表
 */
@Entity
@Table(name = "settlement_records")
public class SettlementRecordEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID merchantId;

    @Column(nullable = false)
    private LocalDate settlementDate;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal soldValue;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal merchantBalance;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private boolean matched;

    @Column(length = 500)
    private String notes;

    public SettlementRecordEntity() {}

    public SettlementRecordEntity(SettlementRecord record) {
        this.id = record.getId();
        this.merchantId = record.getMerchantId();
        this.settlementDate = record.getSettlementDate();
        this.soldValue = record.getSoldValue().getAmount();
        this.merchantBalance = record.getMerchantBalance().getAmount();
        this.currency = record.getSoldValue().getCurrency().getCurrencyCode();
        this.matched = record.isMatched();
        this.notes = record.getNotes();
    }

    public SettlementRecord toDomain() {
        return new SettlementRecord(id, merchantId, settlementDate,
                new Money(soldValue), new Money(merchantBalance), matched, notes);
    }

    public UUID getId() { return id; }
    public UUID getMerchantId() { return merchantId; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public BigDecimal getSoldValue() { return soldValue; }
    public BigDecimal getMerchantBalance() { return merchantBalance; }
    public String getCurrency() { return currency; }
    public boolean isMatched() { return matched; }
    public String getNotes() { return notes; }
}
