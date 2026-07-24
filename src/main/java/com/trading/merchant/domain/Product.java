package com.trading.merchant.domain;

import com.trading.shared.domain.AggregateRoot;
import com.trading.shared.domain.Money;
import com.trading.shared.domain.Sku;
import com.trading.shared.exception.InsufficientInventoryException;

import java.util.UUID;

/**
 * 商品 —— Merchant Bounded Context 的另一个聚合根
 *
 * 一个商品属于某个商家，包含 SKU（唯一编码）、名称、单价、库存数量。
 * SKU 设唯一约束，防止同一编码重复录入。
 *
 * 核心行为：补库存（addStock）和扣库存（decreaseStock）。
 *
 * 为什么 Product 不直接挂在 MerchantAccount 下面作为子实体：
 * 商品数量可能很大（百万级），如果作为 MerchantAccount 内部集合，
 * 每次加载商家都要加载所有商品，性能灾难。
 * 因此 Product 是独立的聚合根，通过 merchantId 关联。
 */
public class Product extends AggregateRoot<UUID> {

    private final Sku sku;
    private String name;
    private Money price;
    private int quantity;
    private UUID merchantId;

    protected Product() { this.sku = null; }

    public Product(UUID id, UUID merchantId, Sku sku, String name, Money price, int quantity) {
        super(id);
        this.merchantId = merchantId;
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public static Product reconstruct(UUID id, UUID merchantId, Sku sku, String name, Money price, int quantity) {
        return new Product(id, merchantId, sku, name, price, quantity);
    }

    /** 补库存：库存量增加 amount（必须为正数） */
    public void addStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock increment must be positive");
        }
        this.quantity += amount;
    }

    /**
     * 扣库存：下单时减少库存数量
     * 库存不足时抛出 InsufficientInventoryException
     */
    public void decreaseStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Decrement amount must be positive");
        }
        if (this.quantity < amount) {
            throw new InsufficientInventoryException(
                    "Insufficient stock for SKU " + sku + ": requested " + amount + ", available " + this.quantity);
        }
        this.quantity -= amount;
    }

    public Sku getSku() { return sku; }
    public String getName() { return name; }
    public Money getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public UUID getMerchantId() { return merchantId; }
}
