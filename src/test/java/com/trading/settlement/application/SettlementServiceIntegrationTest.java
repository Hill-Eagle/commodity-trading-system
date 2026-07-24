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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * SettlementService 集成测试
 *
 * 与单元测试的区别：@SpringBootTest 加载了完整的 Spring 上下文
 * （但 Repository 仍然是 @MockBean，因为结算需要跨 BC 查询，
 * 我们不希望依赖真实数据库中的 merchant 和 order 数据）。
 *
 * 这么做可以在 Spring 容器环境中验证 AOP、事务等行为，
 * 同时通过 Mock 控制外部依赖的数据。
 */
@SpringBootTest
class SettlementServiceIntegrationTest {

    @Autowired
    private SettlementService settlementService;

    @MockBean
    private MerchantAccountRepository merchantAccountRepository;

    @MockBean
    private OrderRepository orderRepository;

    @MockBean
    private SettlementRecordRepository settlementRecordRepository;

    @Test
    void shouldSettleBalancedMerchant() {
        UUID merchantId = UUID.randomUUID();
        MerchantAccount merchant = new MerchantAccount(merchantId, "Test Merchant");
        merchant.credit(new Money(300));
        Order o1 = new Order(UUID.randomUUID(), UUID.randomUUID(), merchantId, UUID.randomUUID(),
                new Sku("A"), 2, new Money(150), new Money(300), OrderStatus.COMPLETED, LocalDateTime.now());

        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.of(merchant));
        when(orderRepository.findByMerchantIdAndCreatedAtBetween(eq(merchantId), any(), any())).thenReturn(List.of(o1));
        when(settlementRecordRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        SettlementRecord record = settlementService.settleMerchant(merchantId, LocalDate.now());
        assertTrue(record.isMatched());
    }

    /** 验证 runDailySettlement 方法至少不抛异常 */
    @Test
    void settlementJobShouldNotThrow() {
        settlementService.runDailySettlement();
    }
}
