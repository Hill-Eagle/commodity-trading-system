package com.trading.settlement.infrastructure;

import com.trading.settlement.domain.SettlementRecord;
import com.trading.settlement.domain.SettlementRecordRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * 结算记录仓储实现
 */
@Repository
public class SettlementRecordRepositoryImpl implements SettlementRecordRepository {

    private final SettlementRecordJpaRepository jpaRepository;

    public SettlementRecordRepositoryImpl(SettlementRecordJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SettlementRecord save(SettlementRecord record) {
        return jpaRepository.save(new SettlementRecordEntity(record)).toDomain();
    }

    @Override
    public List<SettlementRecord> findByMerchantId(UUID merchantId) {
        return jpaRepository.findByMerchantId(merchantId).stream()
                .map(SettlementRecordEntity::toDomain).toList();
    }
}
