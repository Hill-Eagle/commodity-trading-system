package com.trading.user.infrastructure;

import com.trading.user.domain.UserAccount;
import com.trading.user.domain.UserAccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * 用户仓储实现 —— 桥接 Domain Repository 接口和 Spring Data JPA
 */
@Repository
public class UserAccountRepositoryImpl implements UserAccountRepository {

    private final UserAccountJpaRepository jpaRepository;

    public UserAccountRepositoryImpl(UserAccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public UserAccount save(UserAccount account) {
        return jpaRepository.save(new UserAccountEntity(account)).toDomain();
    }

    @Override
    public Optional<UserAccount> findById(UUID id) {
        return jpaRepository.findById(id).map(UserAccountEntity::toDomain);
    }
}
