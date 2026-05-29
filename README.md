# john-sharding-jdbc

订单域分库分表示例：**基因法 order_id**、**buyer/seller 索引投影**、**order_route 路由**、**热温冷归档**。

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
基因定位  → 从 order_id 低位解码库表（热数据可不查 route）
```

## 技术栈

- Java 17
- Spring Boot 3.2
- ShardingSphere JDBC 5.5
- H2（内存库，6 个物理数据源：2 order + 2 buyer + 2 seller）

## 分片规则（Demo）

| 逻辑表 | 分片键 | 算法 |
|--------|--------|------|
| `order_main` | `order_id` | 基因解码（低位 2 bit → 2库×2表） |
| `order_route` | `order_id` | 同上 |
| `buyer_order_index` | `buyer_id` | hash % 4 |
| `seller_order_index` | `seller_id` | hash % 4 |

基因发号：`OrderIdGenerator` 将 `hash(buyer_id) % 4` 嵌入 `order_id` 低位。

## 运行

```bash
cd john-sharding-jdbc
mvn test
mvn spring-boot:run
```

## API 示例

```bash
# 1. 下单（写 main + route，异步写索引）
curl -X POST "http://localhost:8080/api/demo/orders?buyerId=10001&sellerId=20001&itemTitle=手机壳&amount=99"

# 2. 查看基因路由
curl "http://localhost:8080/api/demo/orders/{orderId}/routing"

# 3. 买家列表（走 buyer 索引分片）
curl "http://localhost:8080/api/demo/buyer/10001/orders"

# 4. 卖家列表（走 seller 索引分片）
curl "http://localhost:8080/api/demo/seller/20001/orders"

# 5. 订单详情
curl "http://localhost:8080/api/demo/orders/{orderId}?buyerId=10001"

# 6. 归档到温（打标，索引仍在）
curl -X POST "http://localhost:8080/api/demo/orders/{orderId}/archive/warm"

# 7. 归档到冷（删 main/索引，写冷存，保留 route）
curl -X POST "http://localhost:8080/api/demo/orders/{orderId}/archive/cold"

# 8. 冷数据详情（靠 route → 冷存）
curl "http://localhost:8080/api/demo/orders/{orderId}?buyerId=10001"
```

## 目录说明

```text
id/           基因发号与位段常量
sharding/     ShardingSphere StandardShardingAlgorithm
entity/       实体与 StorageTier
mapper/       JDBC 仓储（逻辑表名）
service/      写、查、归档、冷存、异步索引消费者
controller/   Demo HTTP API
config/       ShardingSphere 数据源与建表
```

## 生产替换

- H2 → MySQL 多实例，修改 `sharding.yaml` 中 `jdbcUrl`
- 异步索引 → Canal / RocketMQ / Kafka 消费
- 冷存 → OSS + Parquet，替换 `ColdStorageService`
- 基因位宽 → 按实际分片数调整 `OrderGeneConstants`
