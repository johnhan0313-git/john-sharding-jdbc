# john-sharding-jdbc

订单域分库分表 **可运行 Demo**：基因法 `order_id`、buyer/seller **索引投影**、`order_route` **路由表**、**热温冷归档**。

## 架构

```text
写入（同步）                     写入（异步，模拟 CDC）
─────────────                   ─────────────────────
order_main  ← 基因分片 order_id    buyer_order_index  ← buyer_id 分片
order_route ← 基因分片 order_id    seller_order_index ← seller_id 分片

读取
────
买家列表  → buyer_order_index（必须带 buyer_id）
卖家列表  → seller_order_index（必须带 seller_id）
订单详情  → order_route 定 tier → main / 冷存
基因定位  → 从 order_id 低位解码库表
```

## 技术栈

- Java 17 + Spring Boot 2.7
- H2 内存库（6 物理数据源：2 order + 2 buyer + 2 seller）
- **路由层**：`PhysicalDataSourceRegistry` + `ShardJdbcSupport`（与 ShardingSphere 规则一致）
- **生产对照**：`src/main/resources/sharding.yaml`（ShardingSphere 5.x 配置参考，算法逻辑同 `OrderGeneConstants`）

## 分片规则

| 逻辑表 | 分片键 | 算法 |
|--------|--------|------|
| `order_main` | `order_id` | 基因解码（低位 2 bit → 2库×2表） |
| `order_route` | `order_id` | 同上 |
| `buyer_order_index` | `buyer_id` | hash % 4 |
| `seller_order_index` | `seller_id` | hash % 4 |

## 运行

```bash
export JAVA_HOME=/path/to/java17
cd john-sharding-jdbc
mvn test
mvn spring-boot:run
```

## API 示例

```bash
# 下单
curl -X POST "http://localhost:8080/api/demo/orders?buyerId=10001&sellerId=20001&itemTitle=手机壳&amount=99"

# 基因路由解释
curl "http://localhost:8080/api/demo/orders/{orderId}/routing"

# 买家 / 卖家列表
curl "http://localhost:8080/api/demo/buyer/10001/orders"
curl "http://localhost:8080/api/demo/seller/20001/orders"

# 详情
curl "http://localhost:8080/api/demo/orders/{orderId}?buyerId=10001"

# 归档温 → 冷
curl -X POST "http://localhost:8080/api/demo/orders/{orderId}/archive/warm"
curl -X POST "http://localhost:8080/api/demo/orders/{orderId}/archive/cold"
```

## 核心类

| 包/类 | 作用 |
|-------|------|
| `id.OrderIdGenerator` | 基因发号 |
| `id.OrderGeneConstants` | 位段与 slot 计算 |
| `sharding.PhysicalDataSourceRegistry` | 物理库表路由 |
| `service.OrderWriteService` | 只写 main + route |
| `service.OrderIndexConsumer` | 异步写 buyer/seller 索引 |
| `service.ArchiveService` | 热→温→冷 |
| `service.ColdStorageService` | 模拟 OSS 冷存 |

## 场景覆盖

1. **基因法**：`order_id` 低位嵌入 `hash(buyer_id)%4`，详情/回调仅凭单号定位库表  
2. **索引投影**：列表走 buyer/seller 窄表，异步维护  
3. **路由表**：`order_route` 记录 tier 与冷存 URI，进冷后 main 删除仍可查详情  
4. **冷热归档**：温打标、冷删索引+main、保留 route  
