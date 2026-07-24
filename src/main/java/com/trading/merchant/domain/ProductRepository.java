package com.trading.merchant.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * 商品仓储接口
 *
 * 额外提供 findBySku：下单时通过 SKU 定位商品
 */
public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findById(UUID id);
    Optional<Product> findBySku(String sku);
}
