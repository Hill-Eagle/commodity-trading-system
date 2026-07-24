package com.trading.order.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 订单仓储接口
 *
 * 额外提供结算所需的 findByMerchantIdAndCreatedAtBetween 查询，
 * 用于结算对账：按商家+时间范围查找所有订单，汇总销售金额。
 */
public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    List<Order> findByMerchantIdAndCreatedAtBetween(UUID merchantId, LocalDateTime from, LocalDateTime to);
}
