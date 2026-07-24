package com.trading.settlement.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SettlementRecordJpaRepository extends JpaRepository<SettlementRecordEntity, UUID> {
    List<SettlementRecordEntity> findByMerchantId(UUID merchantId);
}
