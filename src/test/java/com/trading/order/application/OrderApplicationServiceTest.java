package com.trading.order.application;

import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.MerchantAccountRepository;
import com.trading.merchant.domain.Product;
import com.trading.merchant.domain.ProductRepository;
import com.trading.order.domain.Order;
import com.trading.order.domain.OrderRepository;
import com.trading.order.domain.OrderStatus;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import com.trading.shared.exception.InsufficientBalanceException;
import com.trading.shared.exception.InsufficientInventoryException;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OrderApplicationService 单元测试 —— 最核心的下单逻辑测试
 *
 * 覆盖：
 * - 正常下单成功（验证各聚合状态变更）
 * - 商品不存在
 * - 用户不存在
 * - 余额不足
 * - 库存不足
 * - 订单查询成功/失败
 *
 * 注意：这里使用 @Mock + @ExtendWith(MockitoExtension.class)，
 * 所有 Repository 都是 mock，不操作真实数据库。
 */
@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {

    @Mock private UserAccountRepository userAccountRepository;
    @Mock private MerchantAccountRepository merchantAccountRepository;
    @Mock private ProductRepository productRepository;
    @Mock private OrderRepository orderRepository;

    private OrderApplicationService orderService;

    private UUID userId;
    private UUID merchantId;
    private UUID productId;
    private UserAccount user;
    private MerchantAccount merchant;
    private Product product;

    @BeforeEach
    void setUp() {
        orderService = new OrderApplicationService(userAccountRepository, merchantAccountRepository, productRepository, orderRepository);

        userId = UUID.randomUUID();
        merchantId = UUID.randomUUID();
        productId = UUID.randomUUID();
        user = new UserAccount(userId, "Alice");
        user.deposit(new Money(1000));
        merchant = new MerchantAccount(merchantId, "Merchant");
        product = new Product(productId, merchantId, new Sku("SKU-001"), "Item", new Money(100), 10);
    }

    /**
     * 测试正常的完整下单流程
     *
     * 下单 2 件单价 100 → 用户扣 200，商家收 200，库存减 2（变 8）
     * 验证所有 mock 的 save 都被调用
     */
    @Test
    void shouldPlaceOrderSuccessfully() {
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(product));
        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(user));
        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.of(merchant));
        when(userAccountRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(merchantAccountRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Order order = orderService.placeOrder(userId, "SKU-001", 2);

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(new Money(200), order.getTotalAmount());
        assertEquals(2, order.getQuantity());

        // 验证下单后三个聚合根的状态变化
        assertEquals(new Money(800), user.getBalance());
        assertEquals(new Money(200), merchant.getBalance());
        assertEquals(8, product.getQuantity());
    }

    /** 不存在的 SKU → ResourceNotFoundException */
    @Test
    void shouldThrowWhenProductNotFound() {
        when(productRepository.findBySku("INVALID")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder(userId, "INVALID", 1));
    }

    /** 不存在的用户 → ResourceNotFoundException */
    @Test
    void shouldThrowWhenUserNotFound() {
        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(product));
        when(userAccountRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder(userId, "SKU-001", 1));
    }

    /** 余额 10 不足支付 100 → InsufficientBalanceException */
    @Test
    void shouldThrowWhenInsufficientBalance() {
        user = new UserAccount(userId, "Poor Alice");
        user.deposit(new Money(10));

        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(product));
        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(user));
        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.of(merchant));

        assertThrows(InsufficientBalanceException.class,
                () -> orderService.placeOrder(userId, "SKU-001", 1));
    }

    /**
     * 余额够但库存不足 → InsufficientInventoryException
     * 必须给用户足够余额（10000 > 20*100），否则余额检查先触发
     */
    @Test
    void shouldThrowWhenInsufficientInventory() {
        user = new UserAccount(userId, "Rich Alice");
        user.deposit(new Money(10000));

        when(productRepository.findBySku("SKU-001")).thenReturn(Optional.of(product));
        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(user));
        when(merchantAccountRepository.findById(merchantId)).thenReturn(Optional.of(merchant));

        assertThrows(InsufficientInventoryException.class,
                () -> orderService.placeOrder(userId, "SKU-001", 20));
    }

    @Test
    void shouldGetOrder() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(orderId, userId, merchantId, productId,
                new Sku("SKU-001"), 1, new Money(100), new Money(100),
                OrderStatus.COMPLETED, java.time.LocalDateTime.now());
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        assertEquals(orderId, orderService.getOrder(orderId).getId());
    }

    /** 查询不存在的订单 → ResourceNotFoundException */
    @Test
    void shouldThrowWhenOrderNotFound() {
        when(orderRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrder(UUID.randomUUID()));
    }
}
