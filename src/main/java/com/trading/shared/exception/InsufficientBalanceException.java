package com.trading.shared.exception;

/**
 * 余额不足异常
 *
 * 用户下单时若预存余额 < (单价 × 数量) 则抛出，
 * 由 GlobalExceptionHandler 捕获后返回 400
 */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
