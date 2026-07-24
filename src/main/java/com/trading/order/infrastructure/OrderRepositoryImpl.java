package com.trading.order.infrastructure;

import com.trading.order.domain.Order;
import com.trading.order.domain.OrderRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 订单仓储实现
 */
@Repository
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository jpaRepository;

    public OrderRepositoryImpl(OrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Order save(Order order) {
        return jpaRepository.save(new OrderEntity(order)).toDomain();
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return jpaRepository.findById(id).map(OrderEntity::toDomain);
    }

    @Override
    public List<Order> findByMerchantIdAndCreatedAtBetween(UUID merchantId, LocalDateTime from, LocalDateTime to) {
        return jpaRepository.findByMerchantIdAndCreatedAtBetween(merchantId, from, to)
                .stream().map(OrderEntity::toDomain).toList();
    }
}
