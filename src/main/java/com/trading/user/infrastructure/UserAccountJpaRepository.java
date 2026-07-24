package com.trading.user.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data JPA 接口 —— 自动实现 CRUD
 * 继承 JpaRepository 即可获得 save/findById/findAll 等标准方法
 */
public interface UserAccountJpaRepository extends JpaRepository<UserAccountEntity, UUID> {
}
