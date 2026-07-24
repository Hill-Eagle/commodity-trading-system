package com.trading.user.application;

import com.trading.shared.domain.Money;
import com.trading.shared.exception.ResourceNotFoundException;
import com.trading.user.domain.UserAccount;
import com.trading.user.domain.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 用户应用服务
 *
 * 编排领域对象的操作，处理事务和跨聚合的调用。
 * 应用服务本身不含业务逻辑——它只是调用 UserAccount 的领域方法。
 * 业务规则应全部在 domain 层，方便单元测试。
 */
@Service
public class UserApplicationService {

    private final UserAccountRepository userAccountRepository;

    public UserApplicationService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public UserAccount createUser(String name) {
        UserAccount account = new UserAccount(UUID.randomUUID(), name);
        return userAccountRepository.save(account);
    }

    @Transactional
    public UserAccount deposit(UUID userId, Money amount) {
        UserAccount account = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        account.deposit(amount); // 调用领域方法
        return userAccountRepository.save(account);
    }

    public UserAccount getUser(UUID userId) {
        return userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }
}
