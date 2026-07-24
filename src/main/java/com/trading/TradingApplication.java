package com.trading;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 商品交易系统 — 启动入口
 *
 * 基于 Spring Boot 3.2.4，采用 DDD 分层架构划分为四个 Bounded Context：
 * User（用户）、Merchant（商家）、Order（订单）、Settlement（结算）
 *
 * @EnableScheduling 开启定时任务支持（用于每日结算对账 Job）
 */
@EnableScheduling
@SpringBootApplication
public class TradingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TradingApplication.class, args);
    }
}
