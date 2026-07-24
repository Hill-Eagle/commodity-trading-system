package com.trading.merchant.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MerchantAccountJpaRepository extends JpaRepository<MerchantAccountEntity, UUID> {
}
