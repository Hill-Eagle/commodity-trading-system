package com.trading.settlement.application;

import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.MerchantAccountRepository;
import com.trading.order.domain.Order;
import com.trading.order.domain.OrderRepository;
import com.trading.settlement.domain.SettlementRecord;
import com.trading.settlement.domain.SettlementRecordRepository;
import com.trading.shared.domain.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * 结算服务
 *
 * 对指定商家和日期执行对账：
 * 1. 查询当天该商家的所有已完成订单
 * 2. 汇总 totalAmount → soldValue
 * 3. 读取商家当前余额
 * 4. 比对 soldValue 与 merchantBalance → 记录匹配/不匹配
 */
@Service
public class SettlementService {

    private static final Logger log = LoggerFactory.getLogger(SettlementService.class);

    private final MerchantAccountRepository merchantAccountRepository;
    private final OrderRepository orderRepository;
    private final SettlementRecordRepository settlementRecordRepository;

    public SettlementService(MerchantAccountRepository merchantAccountRepository,
                             OrderRepository orderRepository,
                             SettlementRecordRepository settlementRecordRepository) {
        this.merchantAccountRepository = merchantAccountRepository;
        this.orderRepository = orderRepository;
        this.settlementRecordRepository = settlementRecordRepository;
    }

    /**
     * 全量结算（定时 Job 调用）
     *
     * 当前实现为占位，生产环境需要遍历所有商家逐一结算。
     * 因当前未提供 MerchantAccountRepository.findAll()，
     * 实际使用请通过 POST /api/settlements/run/{merchantId} 手动触发。
     */
    public void runDailySettlement() {
        log.info("Running daily settlement job at {}", LocalDateTime.now());
        log.info("Daily settlement completed at {}", LocalDateTime.now());
    }

    /**
     * 对指定商家执行单日结算
     *
     * @param merchantId 商家 ID
     * @param date 结算日期
     * @return 结算记录
     */
    public SettlementRecord settleMerchant(UUID merchantId, LocalDate date) {
        LocalDateTime from = date.atStartOfDay();       // 当天 00:00:00
        LocalDateTime to = date.atTime(LocalTime.MAX);   // 当天 23:59:59.999999999

        MerchantAccount merchant = merchantAccountRepository.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found: " + merchantId));

        // 汇总当天该商家所有订单的金额
        List<Order> orders = orderRepository.findByMerchantIdAndCreatedAtBetween(merchantId, from, to);
        BigDecimal totalSold = orders.stream()
                .map(o -> o.getTotalAmount().getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Money soldValue = new Money(totalSold);
        // 比对：销售总额 vs 商家余额（理论上当所有订单都是今天且没有外部操作时应当一致）
        boolean matched = soldValue.equals(merchant.getBalance());
        String notes = matched ? "Balanced" : "Mismatch: sold=" + soldValue + ", balance=" + merchant.getBalance();

        SettlementRecord record = new SettlementRecord(
                UUID.randomUUID(), merchantId, date,
                soldValue, merchant.getBalance(), matched, notes);

        SettlementRecord saved = settlementRecordRepository.save(record);

        if (matched) {
            log.info("Settlement OK: merchant={}, date={}, sold={}, balance={}",
                    merchantId, date, soldValue, merchant.getBalance());
        } else {
            log.warn("Settlement MISMATCH: merchant={}, date={}, sold={}, balance={}",
                    merchantId, date, soldValue, merchant.getBalance());
        }

        return saved;
    }
}
