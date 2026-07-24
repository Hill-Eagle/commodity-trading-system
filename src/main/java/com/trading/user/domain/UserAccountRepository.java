package com.trading.user.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * 用户仓储接口（Repository）
 *
 * DDD 中 Repository 封装数据持久化逻辑，
 * 领域层定义接口，基础设施层实现。
 * 这样替换持久化方案（JPA → MyBatis → 事件溯源）时领域层不需要改动。
 */
public interface UserAccountRepository {
    UserAccount save(UserAccount account);
    Optional<UserAccount> findById(UUID id);
}
