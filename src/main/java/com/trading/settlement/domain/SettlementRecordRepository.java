package com.trading.settlement.domain;

import java.util.List;
import java.util.UUID;

/**
 * 结算记录仓储接口
 */
public interface SettlementRecordRepository {
    SettlementRecord save(SettlementRecord record);
    List<SettlementRecord> findByMerchantId(UUID merchantId);
}
