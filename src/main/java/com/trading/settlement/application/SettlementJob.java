package com.trading.settlement.application;

import com.trading.merchant.domain.MerchantAccountRepository;
import com.trading.order.domain.OrderRepository;
import com.trading.settlement.domain.SettlementRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 定时结算任务
 *
 * 使用 @Scheduled 注解，cron 表达式从 application.yml 读取：
 * settlement.cron=0 *&#47;1 * * * *（默认每分钟执行一次，仅用于演示）
 *
 * 生产环境建议改为每天凌晨 2 点执行：0 0 2 * * *
 */
@Component
public class SettlementJob {

    private static final Logger log = LoggerFactory.getLogger(SettlementJob.class);

    private final SettlementService settlementService;
    private final MerchantAccountRepository merchantAccountRepository;
    private final OrderRepository orderRepository;
    private final SettlementRecordRepository settlementRecordRepository;

    public SettlementJob(SettlementService settlementService,
                         MerchantAccountRepository merchantAccountRepository,
                         OrderRepository orderRepository,
                         SettlementRecordRepository settlementRecordRepository) {
        this.settlementService = settlementService;
        this.merchantAccountRepository = merchantAccountRepository;
        this.orderRepository = orderRepository;
        this.settlementRecordRepository = settlementRecordRepository;
    }

    /** 定时触发全量结算 */
    @Scheduled(cron = "${settlement.cron}")
    public void execute() {
        log.info("Scheduled settlement job triggered at {}", LocalDateTime.now());
        settlementService.runDailySettlement();
    }
}
