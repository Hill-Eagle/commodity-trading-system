package com.trading.merchant.application;

import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import com.trading.shared.exception.ResourceNotFoundException;
import com.trading.merchant.domain.MerchantAccount;
import com.trading.merchant.domain.MerchantAccountRepository;
import com.trading.merchant.domain.Product;
import com.trading.merchant.domain.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 商家应用服务
 *
 * 编排商家开户、添加商品、补库存等操作
 */
@Service
public class MerchantApplicationService {

    private final MerchantAccountRepository merchantAccountRepository;
    private final ProductRepository productRepository;

    public MerchantApplicationService(MerchantAccountRepository merchantAccountRepository,
                                      ProductRepository productRepository) {
        this.merchantAccountRepository = merchantAccountRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public MerchantAccount createMerchant(String name) {
        MerchantAccount account = new MerchantAccount(UUID.randomUUID(), name);
        return merchantAccountRepository.save(account);
    }

    /** 商家添加新商品：先校验商家存在，再创建商品 */
    @Transactional
    public Product addProduct(UUID merchantId, String sku, String name, Money price, int quantity) {
        MerchantAccount merchant = merchantAccountRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found: " + merchantId));
        Product product = new Product(UUID.randomUUID(), merchant.getId(), new Sku(sku), name, price, quantity);
        return productRepository.save(product);
    }

    /** 商家补库存：为已有商品增加库存数量 */
    @Transactional
    public Product addStock(UUID productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        product.addStock(quantity);
        return productRepository.save(product);
    }

    public MerchantAccount getMerchant(UUID merchantId) {
        return merchantAccountRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found: " + merchantId));
    }

    public Product getProduct(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
    }
}
