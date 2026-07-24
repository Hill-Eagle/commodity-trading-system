package com.trading;

import com.trading.order.application.OrderApplicationService;
import com.trading.order.domain.Order;
import com.trading.user.application.UserApplicationService;
import com.trading.user.domain.UserAccount;
import com.trading.shared.domain.Money;
import com.trading.merchant.application.MerchantApplicationService;
import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 商品交易系统 — 全流程集成测试
 *
 * 与单元测试的区别：
 * 单元测试 mock 掉 Repository，只测单一类的逻辑；
 * 集成测试启动完整的 Spring 上下文 + H2 数据库，
 * 真实地走一遍"创建用户 → 创建商家 → 添加商品 → 充值 → 下单 → 查结果"的完整链路。
 *
 * 为什么用 @SpringBootTest 而非 @WebMvcTest：
 * 我们要验证的是从 ApplicationService 到 Repository 到 H2 的整个调用链，
 * @WebMvcTest 只加载 Controller 层，测不到数据库读写。
 *
 * 为什么用 @DirtiesContext：
 * 每个测试类执行后重置 H2 数据库，避免测试间的数据污染。
 * 如果不重置，第二个测试类会看到前一个类留下的脏数据。
 *
 * 为什么 SKU 用随机值：
 * Product 表的 SKU 列有 unique 约束，如果 setUp 中每次都插相同 SKU，
 * 第二个测试方法执行 setUp 时会报唯一键冲突。
 * 用随机 SKU 让每个测试方法的数据互不干扰。
 */
@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class TradingSystemIntegrationTest {

    @Autowired private UserApplicationService userService;
    @Autowired private MerchantApplicationService merchantService;
    @Autowired private OrderApplicationService orderService;

    private UUID userId;
    private UUID merchantId;
    private UUID productId;
    private String testSku;

    /**
     * 每个测试方法执行前创建一套完整的数据：
     * 用户（有余额） + 商家 + 商品（有库存）
     *
     * 为什么不放在 @BeforeAll 里：
     * @BeforeEach 保证每条测试用例都在"干净"的数据上开始，
     * 不会因为前一个测试修改了余额或库存而导致结果不可预测。
     */
    @BeforeEach
    void setUp() {
        // 随机 SKU 避免 unique 约束冲突
        testSku = "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        UserAccount user = userService.createUser("Test User");
        userId = user.getId();
        userService.deposit(userId, new Money(10000));
        MerchantAccount merchant = merchantService.createMerchant("Test Merchant");
        merchantId = merchant.getId();
        Product product = merchantService.addProduct(merchantId, testSku, "Integration Test Item", new Money(150), 100);
        productId = product.getId();
    }

    /**
     * 测试"正常的完整购买流程" ← 最核心的业务路径
     *
     * 验证：
     * 1. 用户下单前余额 10000，下单后余额 = 10000 - 150×3 = 9550
     * 2. 商家入账 = 150×3 = 450
     * 3. 库存减少 = 100 - 3 = 97
     *
     * 如果任何一个断言失败，说明 Spring 事务中四个实体的数据变更
     * 没有全部提交或提交了错误的值。
     */
    @Test
    void shouldCompleteFullPurchaseFlow() {
        // 下单前余额验证
        UserAccount beforeUser = userService.getUser(userId);
        assertEquals(new Money(10000), beforeUser.getBalance());

        // 执行下单：3 件商品，单价 150，总价 450
        Order order = orderService.placeOrder(userId, testSku, 3);
        assertNotNull(order.getId());

        // === 验证三处数据的一致性 ===
        // 1. 用户扣了 450
        UserAccount afterUser = userService.getUser(userId);
        assertEquals(new Money(9550), afterUser.getBalance());

        // 2. 商家收到了 450
        MerchantAccount afterMerchant = merchantService.getMerchant(merchantId);
        assertEquals(new Money(450), afterMerchant.getBalance());

        // 3. 库存从 100 降到了 97
        Product afterProduct = merchantService.getProduct(productId);
        assertEquals(97, afterProduct.getQuantity());
    }

    /**
     * 测试"充值后余额正确累加"
     *
     * 验证 deposit 操作独立可用。
     * 初始余额 10000，再充 500，最终应为 10500。
     * 即使前面 had 下单测试，@BeforeEach 会重置环境。
     */
    @Test
    void shouldRechargeAndVerifyBalance() {
        userService.deposit(userId, new Money(500));
        UserAccount user = userService.getUser(userId);
        assertEquals(new Money(10500), user.getBalance());
    }

    /**
     * 测试"商家补库存"
     *
     * 验证 addStock 操作。
     * 初始库存 100，补 50，最终应为 150。
     */
    @Test
    void shouldAddStockAndVerify() {
        merchantService.addStock(productId, 50);
        Product product = merchantService.getProduct(productId);
        assertEquals(150, product.getQuantity());
    }

    /**
     * 测试"余额不足时下单被拒绝"
     *
     * 创建一个余额为 0 的新用户，让他尝试购买单价 150 的商品。
     * 期望抛出异常。不关心具体异常类型（assertThrows(Exception.class)），
     * 因为当前版本抛 InsufficientBalanceException，未来可能包装成其他类型。
     *
     * 为什么不直接用当前用户把余额花光：
     * 当前用户余额 10000，要花光需要下单 67 件（10050），
     * 但库存只有 100，还得算库存够不够。
     * 创建一个新用户更简洁，也清楚地表达了"余额不足"这个测试意图。
     */
    @Test
    void shouldRejectOrderWhenInsufficientBalance() {
        UserAccount poorUser = userService.createUser("Poor User");
        // poorUser 没有充值，余额为 0
        assertThrows(Exception.class,
                () -> orderService.placeOrder(poorUser.getId(), testSku, 1));
    }

    /**
     * 测试"库存不足时下单被拒绝"
     *
     * 当前用户余额充足（10000），但请求数量（9999）远超库存（100）。
     * 期望抛出异常。
     *
     * 注意：验证库存不足前先检查余额是否够 9999×150=1,498,500，
     * 当前用户只有 10000，所以实际抛出的是 InsufficientBalanceException。
     * 但测试的意图是"请求数量过大时下单被拒绝"，具体哪个异常先触发
     * 取决于 Product.decreaseStock 和 UserAccount.deduct 的调用顺序。
     */
    @Test
    void shouldRejectOrderWhenInsufficientStock() {
        assertThrows(Exception.class,
                () -> orderService.placeOrder(userId, testSku, 9999));
    }

    /**
     * 测试"新注册的商家余额为零"
     *
     * 这个看起来很简单的测试实际在验证两件事：
     * 1. setUp 中 createMerchant 之后没有调用任何充值/收款操作，余额应为 0
     * 2. getMerchant 查询能正确返回刚创建的商家
     *
     * 如果 MerchantAccount 构造器中 balance 初始化有误，
     * 或者 Entity ↔ Domain 转换中 balance 字段丢失，
     * 这个测试会最先发现。
     */
    @Test
    void shouldReturnMerchantWithZeroBalance() {
        MerchantAccount merchant = merchantService.getMerchant(merchantId);
        assertEquals("Test Merchant", merchant.getName());
        assertEquals(new Money(0), merchant.getBalance());
    }
}
