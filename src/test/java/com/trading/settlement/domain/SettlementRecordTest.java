package com.trading.settlement.domain;

import com.trading.shared.domain.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** SettlementRecord 领域对象测试 */
class SettlementRecordTest {

    /** 销售总额与余额一致 → matched = true */
    @Test
    void shouldCreateSettlementRecord() {
        UUID id = UUID.randomUUID();
        UUID merchantId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        Money sold = new Money(500);
        Money balance = new Money(500);

        SettlementRecord record = new SettlementRecord(id, merchantId, date, sold, balance, true, "Balanced");

        assertEquals(id, record.getId());
        assertEquals(merchantId, record.getMerchantId());
        assertEquals(date, record.getSettlementDate());
        assertEquals(sold, record.getSoldValue());
        assertEquals(balance, record.getMerchantBalance());
        assertTrue(record.isMatched());
        assertEquals("Balanced", record.getNotes());
    }

    /** 销售总额与余额不一致 → matched = false */
    @Test
    void shouldMarkMismatch() {
        SettlementRecord record = new SettlementRecord(
                UUID.randomUUID(), UUID.randomUUID(), LocalDate.now(),
                new Money(500), new Money(450), false, "Mismatch");
        assertFalse(record.isMatched());
    }
}
