package com.trading.order.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA 接口
 *
 * findByMerchantIdAndCreatedAtBetween 由 Spring Data 根据方法名自动推导 SQL，
 * 不需要手动写 JPQL。方法命名遵循 findBy{字段}And{字段}Between 约定。
 */
public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {
    List<OrderEntity> findByMerchantIdAndCreatedAtBetween(UUID merchantId, LocalDateTime from, LocalDateTime to);
}
