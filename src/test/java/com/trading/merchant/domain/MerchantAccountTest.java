package com.trading.merchant.domain;

import com.trading.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** MerchantAccount 领域对象测试 */
class MerchantAccountTest {

    private MerchantAccount account;
    private UUID merchantId;

    @BeforeEach
    void setUp() {
        merchantId = UUID.randomUUID();
        account = new MerchantAccount(merchantId, "Merchant A");
    }

    /** 新商家余额为 0 */
    @Test
    void shouldCreateWithZeroBalance() {
        assertTrue(account.getBalance().isZero());
        assertEquals("Merchant A", account.getName());
    }

    /** 收款后余额应增加 */
    @Test
    void shouldCredit() {
        account.credit(new Money(500));
        assertEquals(new Money(500), account.getBalance());
    }

    /** 多次收款应累加 */
    @Test
    void shouldAccumulateCredits() {
        account.credit(new Money(200));
        account.credit(new Money(300));
        assertEquals(new Money(500), account.getBalance());
    }

    /** reconstruct 应正确还原任意余额 */
    @Test
    void shouldReconstruct() {
        MerchantAccount reconstructed = MerchantAccount.reconstruct(merchantId, "Merchant B", new Money(1000));
        assertEquals(new Money(1000), reconstructed.getBalance());
    }
}
