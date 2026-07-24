# 商品交易系统 (Commodity Trading System)

基于 **Spring Boot 3.2.4** + **DDD 领域驱动设计** 的商品交易系统，支持用户充值、商家管理、下单购买和每日结算对账。

## 技术栈

| 层级 | 技术 | 说明 |
|---|---|---|
| 开发语言 | Java 17 | |
| 框架 | Spring Boot 3.2.4 / Spring Data JPA | |
| 数据库 | H2 (内存) | 无需安装，开箱即用，可切换为 PostgreSQL |
| 构建工具 | Maven | |
| 测试 | JUnit 5 + Mockito + JaCoCo | 89 个测试，覆盖率 **91.6%** |
| 设计范式 | DDD (Domain-Driven Design) | 4 个 Bounded Context |

## 领域架构

```
┌──────────────────────────────────────────────────────────────┐
│                     Interfaces (REST API)                     │
├──────────┬──────────┬──────────┬──────────┬──────────────────┤
│  User    │ Merchant │  Order   │Settlement│                  │
│ Controller│Controller│Controller│Controller│                  │
├──────────┴──────────┴──────────┴──────────┴──────────────────┤
│                    Application Services                       │
├──────────┬──────────┬──────────┬──────────┬──────────────────┤
│  User    │ Merchant │  Order   │Settlement│                  │
│ AppSvc   │ AppSvc   │ AppSvc   │  Service  │                  │
├──────────┴──────────┴──────────┴──────────┴──────────────────┤
│                       Domain Layer                           │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────┐  │
│  │  User    │  │ Merchant │  │  Order   │  │ Settlement   │  │
│  │ Account  │  │ Account  │  │          │  │ Record       │  │
│  │          │  │ Product  │  │          │  │              │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────────┘  │
├──────────────────────────────────────────────────────────────┤
│                   Infrastructure (JPA / H2)                   │
└──────────────────────────────────────────────────────────────┘
```

### 四个 Bounded Context

| Bounded Context | 聚合根 | 核心职责 | REST API |
|---|---|---|---|
| **User** | `UserAccount` | 用户注册、预存充值、扣款 | `/api/users/**` |
| **Merchant** | `MerchantAccount`, `Product` | 商家注册、商品上架、补库存 | `/api/merchants/**` |
| **Order** | `Order` | 下单（协调扣款+收款+减库存） | `/api/orders/**` |
| **Settlement** | `SettlementRecord` | 每日对账（销售 vs 余额） | `/api/settlements/**` |

## 快速开始

```bash
# 1. 克隆项目
git clone <your-repo-url>
cd commodity-trading-system

# 2. 编译并运行测试
mvn clean test

# 3. 启动服务
mvn spring-boot:run
# 或
mvn package -DskipTests
java -jar target/commodity-trading-system-1.0.0.jar
```

服务启动后访问：

- **API 基地址**：`http://localhost:8080`
- **H2 数据库控制台**：`http://localhost:8080/h2-console`（JDBC URL: `jdbc:h2:mem:tradingdb`）

## API 文档

### 用户模块

```bash
# 创建用户
POST /api/users
{"name": "Alice"}

# 查询用户
GET /api/users/{userId}

# 充值（只支持 CNY）
POST /api/users/{userId}/deposit
{"amount": 100000}
```

### 商家模块

```bash
# 创建商家
POST /api/merchants
{"name": "Best Shop"}

# 查询商家
GET /api/merchants/{merchantId}

# 添加商品（SKU 唯一，自动转大写）
POST /api/merchants/{merchantId}/products
{"sku": "MACBOOK-PRO", "name": "MacBook Pro", "price": 19999, "quantity": 10}

# 补库存
POST /api/merchants/products/{productId}/stock
{"quantity": 5}

# 查询商品
GET /api/merchants/products/{productId}
```

### 订单模块

```bash
# 下单（扣用户余额 → 加商家余额 → 减库存，事务保证原子性）
POST /api/orders
{"userId": "...", "sku": "MACBOOK-PRO", "quantity": 2}

# 查询订单
GET /api/orders/{orderId}
```

### 结算模块

```bash
# 执行结算对账
POST /api/settlements/run/{merchantId}?date=2026-07-23
# 不传 date 时默认当天
POST /api/settlements/run/{merchantId}
```

## 端到端演示流程

```bash
# 1. 创建用户并充值
curl -s -X POST http://localhost:8080/api/users -H 'Content-Type: application/json' -d '{"name":"Alice"}'
curl -s -X POST http://localhost:8080/api/users/{userId}/deposit -H 'Content-Type: application/json' -d '{"amount":100000}'

# 2. 创建商家并上架商品
curl -s -X POST http://localhost:8080/api/merchants -H 'Content-Type: application/json' -d '{"name":"Best Shop"}'
curl -s -X POST http://localhost:8080/api/merchants/{merchantId}/products -H 'Content-Type: application/json' -d '{"sku":"MACBOOK-PRO","name":"MacBook Pro","price":19999,"quantity":10}'

# 3. 用户下单 2 台
curl -s -X POST http://localhost:8080/api/orders -H 'Content-Type: application/json' -d '{"userId":"...","sku":"MACBOOK-PRO","quantity":2}'

# 4. 结算对账
curl -s -X POST http://localhost:8080/api/settlements/run/{merchantId}
# 返回: {"matched":true, "soldValue":39998.00, "merchantBalance":39998.00, "notes":"Balanced"}
```

## 测试

```bash
# 运行全部测试并生成覆盖率报告
mvn clean test

# 覆盖率报告位置
target/site/jacoco/index.html
```

| 包 | 指令覆盖率 |
|---|---|
| user/domain | 95.7% |
| user/application | 100% |
| user/infrastructure | 100% |
| user/interfaces | 100% |
| merchant/domain | 93.1% |
| merchant/application | 87.5% |
| merchant/infrastructure | 88.0% |
| merchant/interfaces | 100% |
| order/domain | 100% |
| order/application | 95.5% |
| order/infrastructure | 69.2% |
| order/interfaces | 100% |
| settlement/domain | 100% |
| settlement/application | 97.4% |
| settlement/infrastructure | 65.2% |
| settlement/interfaces | 100% |
| **Total** | **91.6%** |

## 设计要点

- **DDD 四层架构**：每个 Bounded Context 严格分为 `domain / application / infrastructure / interfaces`
- **值对象不可变**：`Money` 用 `BigDecimal` 避免浮点误差，自动截断 2 位小数，运算返回新对象
- **Entity / Domain 分离**：JPA `@Entity` 与领域对象分开，持久化变更不影响领域模型
- **事务原子性**：下单操作在一个 `@Transactional` 中完成用户扣款、商家收款、库存扣减，防止资损
- **防御式校验**：余额不足 / 库存不足 / 资源不存在 均有明确的异常类型
- **统一错误响应**：全局异常处理返回格式一致的 `{"error": "..."}`

## 扩展方向

- 替换 H2 → PostgreSQL（改 `application.yml` 的 datasource 配置）
- 集成 Kafka 实现事件溯源（替换 infrastructure 层即可，domain 层无需改动）
- 对接 OAuth 2.0 / OpenID Connect 认证
- Docker 容器化部署
