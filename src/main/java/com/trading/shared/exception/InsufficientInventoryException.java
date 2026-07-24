package com.trading.shared.exception;

/**
 * 库存不足异常
 *
 * 下单时若商品库存 < 购买数量则抛出，
 * 由 GlobalExceptionHandler 捕获后返回 400
 */
public class InsufficientInventoryException extends RuntimeException {
    public InsufficientInventoryException(String message) {
        super(message);
    }
}
