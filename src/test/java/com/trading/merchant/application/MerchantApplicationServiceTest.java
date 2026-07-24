package com.trading.merchant.application;

import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.MerchantAccountRepository;
import com.trading.merchant.domain.Product;
import com.trading.merchant.domain.ProductRepository;
import com.trading.shared.domain.Money;
import com.trading.shared.exception.ResourceNotFoundException;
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
 * MerchantApplicationService 测试
 *
 * 通过 @Mock 隔离 Repository，只测编排逻辑。
 */
@ExtendWith(MockitoExtension.class)
class MerchantApplicationServiceTest {

    @Mock
    private MerchantAccountRepository merchantAccountRepository;
    @Mock
    private ProductRepository productRepository;

    private MerchantApplicationService merchantService;

    @BeforeEach
    void setUp() {
        merchantService = new MerchantApplicationService(merchantAccountRepository, productRepository);
    }

    @Test
    void shouldCreateMerchant() {
        when(merchantAccountRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        MerchantAccount merchant = merchantService.createMerchant("Merchant A");
        assertNotNull(merchant.getId());
        assertEquals("Merchant A", merchant.getName());
    }

    /** 为已有商家添加商品 */
    @Test
    void shouldAddProduct() {
        UUID merchantId = UUID.randomUUID();
        MerchantAccount merchant = new MerchantAccount(merchantId, "Merchant A");
        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.of(merchant));
        when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Product product = merchantService.addProduct(merchantId, "SKU-001", "Test Product", new Money(100), 10);
        assertEquals("SKU-001", product.getSku().getValue());
        assertEquals(merchantId, product.getMerchantId());
    }

    /** 为已有商品补库存 */
    @Test
    void shouldAddStock() {
        UUID productId = UUID.randomUUID();
        Product product = new Product(productId, UUID.randomUUID(),
                new com.trading.shared.domain.Sku("SKU-001"), "Test", new Money(50), 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Product updated = merchantService.addStock(productId, 5);
        assertEquals(15, updated.getQuantity());
    }

    /** 向不存在的商家添加商品应抛异常 */
    @Test
    void shouldThrowWhenMerchantNotFound() {
        UUID merchantId = UUID.randomUUID();
        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> merchantService.addProduct(merchantId, "S", "N", new Money(10), 1));
    }

    /** 为不存在的商品补库存应抛异常 */
    @Test
    void shouldThrowWhenProductNotFound() {
        when(productRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> merchantService.addStock(UUID.randomUUID(), 5));
    }
}
