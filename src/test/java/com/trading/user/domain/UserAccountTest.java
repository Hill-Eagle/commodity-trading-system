package com.trading.user.domain;

import com.trading.shared.domain.Money;
import com.trading.shared.exception.InsufficientBalanceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UserAccount 聚合根测试
 *
 * 领域对象测试不依赖 Spring / 数据库，纯内存执行。
 * 覆盖：正常创建、充值、扣款、余额不足、null 充值、工厂方法 reconstruct
 */
class UserAccountTest {

    private UserAccount account;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        account = new UserAccount(userId, "Alice");
    }

    /** 新创建的用户余额为 0 */
    @Test
    void shouldCreateWithZeroBalance() {
        assertEquals(userId, account.getId());
        assertEquals("Alice", account.getName());
        assertTrue(account.getBalance().isZero());
    }

    @Test
    void shouldDepositMoney() {
        account.deposit(new Money(100));
        assertEquals(new Money(100), account.getBalance());
    }

    /** 多次充值应累加 */
    @Test
    void shouldAccumulateDeposits() {
        account.deposit(new Money(50));
        account.deposit(new Money(30));
        assertEquals(new Money(80), account.getBalance());
    }

    /** 充值后扣款，余额正确减少 */
    @Test
    void shouldDeductMoney() {
        account.deposit(new Money(100));
        account.deduct(new Money(40));
        assertEquals(new Money(60), account.getBalance());
    }

    /** 扣款超过余额应抛 InsufficientBalanceException */
    @Test
    void shouldThrowOnInsufficientBalance() {
        account.deposit(new Money(50));
        assertThrows(InsufficientBalanceException.class, () -> account.deduct(new Money(100)));
    }

    /** null 或零金额的充值应被拒绝 */
    @Test
    void shouldThrowOnNullDeposit() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(null));
    }

    /** reconstruct 应恢复任意余额（可从持久化正确还原） */
    @Test
    void shouldReconstructWithBalance() {
        UserAccount reconstructed = UserAccount.reconstruct(userId, "Bob", new Money(200));
        assertEquals(userId, reconstructed.getId());
        assertEquals("Bob", reconstructed.getName());
        assertEquals(new Money(200), reconstructed.getBalance());
    }
}
