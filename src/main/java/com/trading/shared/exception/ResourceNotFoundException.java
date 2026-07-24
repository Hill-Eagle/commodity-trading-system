package com.trading.shared.exception;

/**
 * 资源不存在异常
 *
 * 当请求的用户/商家/商品/订单等资源在数据库中找不到时抛出，
 * 由 GlobalExceptionHandler 捕获后返回 404
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
