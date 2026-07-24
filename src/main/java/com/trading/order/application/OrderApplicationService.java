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
import com.trading.shared.exception.ResourceNotFoundException;
import com.trading.user.domain.UserAccount;
import com.trading.user.domain.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 订单应用服务 —— 下单核心流程
 *
 * 这是整个系统中最重要的方法，涉及三个 Bounded Context 的数据变更：
 * 1. 用户扣款（UserAccount.deduct）
 * 2. 商品扣库存（Product.decreaseStock）
 * 3. 商家收款（MerchantAccount.credit）
 * 4. 创建订单记录（Order）
 *
 * 为什么在应用层而非领域层编排：
 * 下单涉及四个不同的聚合根（UserAccount／Product／MerchantAccount／Order），
 * DDD 中跨聚合的操作应由应用服务协调，领域层只负责单聚合内的不变条件。
 *
 * 为什么所有 save 需在同一个 @Transactional 中：
 * 保证这四步操作的原子性——任何一步失败则全部回滚，
 * 不会出现"扣了用户钱但没给商家加上"的资损情况。
 */
@Service
public class OrderApplicationService {

    private static final Logger log = LoggerFactory.getLogger(OrderApplicationService.class);

    private final UserAccountRepository userAccountRepository;
    private final MerchantAccountRepository merchantAccountRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderApplicationService(UserAccountRepository userAccountRepository,
                                   MerchantAccountRepository merchantAccountRepository,
                                   ProductRepository productRepository,
                                   OrderRepository orderRepository) {
        this.userAccountRepository = userAccountRepository;
        this.merchantAccountRepository = merchantAccountRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * 下单
     *
     * 业务流程：SKU 查商品 → 查用户 → 查商家 → 计算总价 → 扣款 → 扣库存 → 商家入账 → 记录订单
     * 异常场景：商品不存在 / 用户不存在 / 商家不存在 / 余额不足 / 库存不足 均抛出对应异常
     */
    @Transactional
    public Order placeOrder(UUID userId, String skuValue, int quantity) {
        Sku sku = new Sku(skuValue);
        // 1. 通过 SKU 定位商品（含所属商家和价格信息）
        Product product = productRepository.findBySku(sku.getValue())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found for SKU: " + skuValue));

        // 2. 加载用户
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        // 3. 加载商家
        MerchantAccount merchant = merchantAccountRepository.findById(product.getMerchantId())
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found: " + product.getMerchantId()));

        Money totalCost = product.getPrice().multiply(quantity);

        // 4. 执行领域操作（会触发余额/库存校验，不通过会抛异常）
        user.deduct(totalCost);
        product.decreaseStock(quantity);
        merchant.credit(totalCost);

        // 5. 持久化变更
        userAccountRepository.save(user);
        productRepository.save(product);
        merchantAccountRepository.save(merchant);

        // 6. 记录订单
        Order order = new Order(UUID.randomUUID(), userId, merchant.getId(), product.getId(),
                sku, quantity, product.getPrice(), totalCost, OrderStatus.COMPLETED, LocalDateTime.now());
        Order saved = orderRepository.save(order);

        log.info("Order {} completed: user={}, merchant={}, sku={}, qty={}, total={}",
                saved.getId(), userId, merchant.getId(), sku, quantity, totalCost);

        return saved;
    }

    public Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }
}
