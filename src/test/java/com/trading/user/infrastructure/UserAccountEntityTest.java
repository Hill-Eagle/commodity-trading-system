package com.trading.user.infrastructure;

import com.trading.shared.domain.Money;
import com.trading.user.domain.UserAccount;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UserAccountEntity 的 Entity ↔ Domain 转换测试
 *
 * 验证 JPA Entity 的 toDomain / 构造方法是否正确地
 * 在 DB 格式（BigDecimal + currency）和领域格式（Money）之间转换。
 * 这种测试很容易遗漏，但一旦字段映射出错会直接导致数据错乱。
 */
class UserAccountEntityTest {

    /** Domain → Entity → Domain 往返后数据不丢失 */
    @Test
    void shouldRoundTripToDomain() {
        UserAccount original = UserAccount.reconstruct(UUID.randomUUID(), "Alice", new Money(500));

        UserAccountEntity entity = new UserAccountEntity(original);
        UserAccount restored = entity.toDomain();

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getName(), restored.getName());
        assertEquals(original.getBalance(), restored.getBalance());
    }

    /** 补充测试覆盖无参构造（JPA 反射调用） */
    @Test
    void shouldAccessEntityFields() {
        UUID id = UUID.randomUUID();
        UserAccountEntity entity = new UserAccountEntity();
        assertNull(entity.getCurrency());
        assertNull(entity.getId());
        assertNull(entity.getName());
        assertNull(entity.getBalance());
    }
}
