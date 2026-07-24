package com.trading.order.domain;

/**
 * 订单状态枚举
 *
 * COMPLETED — 下单成功（余额已扣、商家已收、库存已减）
 * FAILED    — 下单失败（保留备用，当前版本若失败直接抛异常，不会写入订单表）
 */
public enum OrderStatus {
    COMPLETED,
    FAILED
}
