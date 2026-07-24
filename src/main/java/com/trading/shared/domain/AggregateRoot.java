package com.trading.shared.domain;

import java.io.Serializable;
import java.util.Objects;

/**
 * 聚合根（Aggregate Root）基类
 *
 * DDD 中聚合根是整个聚合的入口，外部只能通过聚合根来操作聚合内的实体。
 * 所有聚合根继承此类，获得统一的 ID 和 equals/hashCode 实现。
 *
 * equals 只比较 ID —— 同一 ID 的聚合根视为同一个，无论其他字段是否变化
 */
public abstract class AggregateRoot<ID> implements Serializable {
    private ID id;

    protected AggregateRoot() {}

    protected AggregateRoot(ID id) {
        this.id = id;
    }

    public ID getId() {
        return id;
    }

    protected void setId(ID id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AggregateRoot<?> that = (AggregateRoot<?>) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
