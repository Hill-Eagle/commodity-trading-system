package com.trading.user.application;

import com.trading.shared.domain.Money;
import com.trading.shared.exception.ResourceNotFoundException;
import com.trading.user.domain.UserAccount;
import com.trading.user.domain.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UserApplicationService 测试
 *
 * 使用 @Mock 替代真实的 Repository，
 * 只测 UserApplicationService 本身的编排逻辑是否正确。
 * 数据库操作是否生效由集成测试（TradingSystemIntegrationTest）覆盖。
 */
@ExtendWith(MockitoExtension.class)
class UserApplicationServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    private UserApplicationService userService;

    @BeforeEach
    void setUp() {
        userService = new UserApplicationService(userAccountRepository);
    }

    @Test
    void shouldCreateUser() {
        // 模拟 save 返回传入的对象（不做真实持久化）
        when(userAccountRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        UserAccount user = userService.createUser("Alice");
        assertNotNull(user.getId());
        assertEquals("Alice", user.getName());
        assertTrue(user.getBalance().isZero());
    }

    @Test
    void shouldDeposit() {
        UUID userId = UUID.randomUUID();
        UserAccount account = new UserAccount(userId, "Alice");
        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(account));
        when(userAccountRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        UserAccount result = userService.deposit(userId, new Money(200));
        assertEquals(new Money(200), result.getBalance());
    }

    /** 对不存在的用户充值应抛异常 */
    @Test
    void shouldThrowWhenUserNotFoundForDeposit() {
        UUID userId = UUID.randomUUID();
        when(userAccountRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.deposit(userId, new Money(50)));
    }

    @Test
    void shouldGetUser() {
        UUID userId = UUID.randomUUID();
        UserAccount account = new UserAccount(userId, "Bob");
        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(account));
        assertEquals("Bob", userService.getUser(userId).getName());
    }

    /** 查询不存在的用户应抛异常 */
    @Test
    void shouldThrowWhenUserNotFoundForGet() {
        when(userAccountRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.getUser(UUID.randomUUID()));
    }
}
