package com.trading.merchant.infrastructure;

import com.trading.merchant.domain.MerchantAccount;
import com.trading.shared.domain.Money;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** MerchantAccountEntity 转换测试 */
class MerchantAccountEntityTest {

    @Test
    void shouldRoundTripToDomain() {
        MerchantAccount original = MerchantAccount.reconstruct(UUID.randomUUID(), "Shop", new Money(999));

        MerchantAccountEntity entity = new MerchantAccountEntity(original);
        MerchantAccount restored = entity.toDomain();

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getName(), restored.getName());
        assertEquals(original.getBalance(), restored.getBalance());
    }

    /** 覆盖无参构造（JPA 反射用） */
    @Test
    void shouldAccessFields() {
        MerchantAccountEntity entity = new MerchantAccountEntity();
        assertNull(entity.getCurrency());
    }
}
