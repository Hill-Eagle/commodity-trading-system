package com.trading.merchant.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * 商家账户仓储接口
 */
public interface MerchantAccountRepository {
    MerchantAccount save(MerchantAccount account);
    Optional<MerchantAccount> findById(UUID id);
}
