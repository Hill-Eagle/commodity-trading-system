package com.trading.settlement.application;

import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.MerchantAccountRepository;
import com.trading.order.domain.Order;
import com.trading.order.domain.OrderRepository;
import com.trading.order.domain.OrderStatus;
import com.trading.settlement.domain.SettlementRecord;
import com.trading.settlement.domain.SettlementRecordRepository;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SettlementService 单元测试（Mock 模式）
 *
 * 用 @Mock 隔离 Repository，验证对账逻辑本身：
 * - 金额匹配 → matched = true
 * - 金额不匹配 → matched = false
 * - 商家不存在 → 抛异常
 */
@ExtendWith(MockitoExtension.class)
class SettlementServiceTest {

    @Mock private MerchantAccountRepository merchantAccountRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private SettlementRecordRepository settlementRecordRepository;

    private SettlementService settlementService;
    private UUID merchantId;
    private MerchantAccount merchant;

    @BeforeEach
    void setUp() {
        settlementService = new SettlementService(merchantAccountRepository, orderRepository, settlementRecordRepository);
        merchantId = UUID.randomUUID();
        merchant = new MerchantAccount(merchantId, "Test Merchant");
    }

    /** 销售总额 500 = 商家余额 500 → 结算匹配 */
    @Test
    void shouldCreateBalancedSettlement() {
        merchant.credit(new Money(500));
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(), merchantId, UUID.randomUUID(),
                new Sku("A"), 5, new Money(100), new Money(500), OrderStatus.COMPLETED, LocalDateTime.now());

        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.of(merchant));
        when(orderRepository.findByMerchantIdAndCreatedAtBetween(eq(merchantId), any(), any()))
                .thenReturn(List.of(order));
        when(settlementRecordRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        SettlementRecord record = settlementService.settleMerchant(merchantId, LocalDate.now());
        assertTrue(record.isMatched());
        assertEquals(new Money(500), record.getSoldValue());
        assertEquals(new Money(500), record.getMerchantBalance());
    }

    /** 销售总额 500 ≠ 商家余额 300 → 结算不匹配 */
    @Test
    void shouldCreateMismatchedSettlement() {
        merchant.credit(new Money(300));
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID(), merchantId, UUID.randomUUID(),
                new Sku("A"), 5, new Money(100), new Money(500), OrderStatus.COMPLETED, LocalDateTime.now());

        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.of(merchant));
        when(orderRepository.findByMerchantIdAndCreatedAtBetween(eq(merchantId), any(), any()))
                .thenReturn(List.of(order));
        when(settlementRecordRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        SettlementRecord record = settlementService.settleMerchant(merchantId, LocalDate.now());
        assertFalse(record.isMatched());
        assertTrue(record.getNotes().contains("Mismatch"));
    }

    /** 不存在的商家 → RuntimeException */
    @Test
    void shouldThrowWhenMerchantNotFound() {
        when(merchantAccountRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
                () -> settlementService.settleMerchant(UUID.randomUUID(), LocalDate.now()));
    }
}
