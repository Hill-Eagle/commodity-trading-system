package com.trading.settlement.infrastructure;

import com.trading.settlement.domain.SettlementRecord;
import com.trading.shared.domain.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** SettlementRecordEntity 转换测试 */
class SettlementRecordEntityTest {

    @Test
    void shouldRoundTripToDomain() {
        SettlementRecord original = new SettlementRecord(
                UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2026, 7, 23),
                new Money(1000), new Money(1000), true, "Balanced");

        SettlementRecordEntity entity = new SettlementRecordEntity(original);
        SettlementRecord restored = entity.toDomain();

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getMerchantId(), restored.getMerchantId());
        assertEquals(original.getSettlementDate(), restored.getSettlementDate());
        assertEquals(original.getSoldValue(), restored.getSoldValue());
        assertEquals(original.getMerchantBalance(), restored.getMerchantBalance());
        assertEquals(original.isMatched(), restored.isMatched());
    }

    /** 覆盖无参构造，验证默认 matched 值 */
    @Test
    void noArgConstructorShouldCreateEmpty() {
        SettlementRecordEntity entity = new SettlementRecordEntity();
        assertFalse(entity.isMatched());
    }
}
