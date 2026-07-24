package com.trading.merchant.infrastructure;

import com.trading.merchant.domain.Product;
import com.trading.merchant.domain.ProductRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * 商品仓储实现
 */
@Repository
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductJpaRepository jpaRepository;

    public ProductRepositoryImpl(ProductJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = new ProductEntity(product);
        ProductEntity saved = jpaRepository.save(entity);

        // 同步 quantity：JPA merge 可能覆盖 entity 的 quantity，
        // 显式再 set 一次保证库存变更持久化
        saved.setQuantity(product.getQuantity());
        saved = jpaRepository.save(saved);
        return saved.toDomain();
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return jpaRepository.findById(id).map(ProductEntity::toDomain);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return jpaRepository.findBySku(sku).map(ProductEntity::toDomain);
    }
}
