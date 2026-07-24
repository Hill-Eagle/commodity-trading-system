package com.trading.merchant.infrastructure;

import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.MerchantAccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * 商家账户仓储实现
 */
@Repository
public class MerchantAccountRepositoryImpl implements MerchantAccountRepository {

    private final MerchantAccountJpaRepository jpaRepository;

    public MerchantAccountRepositoryImpl(MerchantAccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public MerchantAccount save(MerchantAccount account) {
        return jpaRepository.save(new MerchantAccountEntity(account)).toDomain();
    }

    @Override
    public Optional<MerchantAccount> findById(UUID id) {
        return jpaRepository.findById(id).map(MerchantAccountEntity::toDomain);
    }
}
