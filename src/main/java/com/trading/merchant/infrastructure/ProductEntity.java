package com.trading.merchant.infrastructure;

import com.trading.merchant.domain.Product;
import com.trading.shared.domain.Sku;
import com.trading.shared.domain.Money;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA 实体 —— 商品表
 *
 * SKU 列上设 unique = true，防止相同 SKU 的商品重复录入。
 */
@Entity
@Table(name = "products")
public class ProductEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID merchantId;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private int quantity;

    public ProductEntity() {}

    public ProductEntity(Product domain) {
        this.id = domain.getId();
        this.merchantId = domain.getMerchantId();
        this.sku = domain.getSku().getValue();
        this.name = domain.getName();
        this.price = domain.getPrice().getAmount();
        this.currency = domain.getPrice().getCurrency().getCurrencyCode();
        this.quantity = domain.getQuantity();
    }

    public Product toDomain() {
        return Product.reconstruct(id, merchantId, new Sku(sku), name, new Money(price), quantity);
    }

    public UUID getId() { return id; }
    public UUID getMerchantId() { return merchantId; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
