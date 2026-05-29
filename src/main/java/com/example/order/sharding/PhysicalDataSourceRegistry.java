package com.example.order.sharding;

import com.example.order.id.OrderGeneConstants;
import com.zaxxer.hikari.HikariDataSource;
import lombok.Getter;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 物理数据源注册表：演示分库分表路由，生产可替换为 ShardingSphere（见 sharding.yaml）。
 */
@Component
public class PhysicalDataSourceRegistry {

    private static final String H2_BASE = "jdbc:h2:mem:%s;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE";

    @Getter
    private final Map<String, DataSource> orderDataSources = new HashMap<>();
    @Getter
    private final Map<String, DataSource> buyerDataSources = new HashMap<>();
    @Getter
    private final Map<String, DataSource> sellerDataSources = new HashMap<>();

    public PhysicalDataSourceRegistry() {
        orderDataSources.put("ds_order_0", create("ds_order_0"));
        orderDataSources.put("ds_order_1", create("ds_order_1"));
        buyerDataSources.put("ds_buyer_0", create("ds_buyer_0"));
        buyerDataSources.put("ds_buyer_1", create("ds_buyer_1"));
        sellerDataSources.put("ds_seller_0", create("ds_seller_0"));
        sellerDataSources.put("ds_seller_1", create("ds_seller_1"));
    }

    private DataSource create(String dbName) {
        HikariDataSource ds = new HikariDataSource();
        ds.setDriverClassName("org.h2.Driver");
        ds.setJdbcUrl(H2_BASE.formatted(dbName));
        ds.setUsername("sa");
        ds.setPassword("");
        ds.setMaximumPoolSize(4);
        return ds;
    }

    public RoutedTarget routeOrder(long orderId) {
        int gene = OrderGeneConstants.extractGene(orderId);
        String ds = "ds_order_" + OrderGeneConstants.toDbIndex(gene);
        String table = "order_main_" + OrderGeneConstants.toTableIndex(gene);
        return new RoutedTarget(orderDataSources.get(ds), table);
    }

    public RoutedTarget routeOrderRoute(long orderId) {
        int gene = OrderGeneConstants.extractGene(orderId);
        String ds = "ds_order_" + OrderGeneConstants.toDbIndex(gene);
        String table = "order_route_" + OrderGeneConstants.toTableIndex(gene);
        return new RoutedTarget(orderDataSources.get(ds), table);
    }

    public RoutedTarget routeBuyerIndex(long buyerId) {
        int slot = OrderGeneConstants.geneFromBuyerId(buyerId);
        String ds = "ds_buyer_" + OrderGeneConstants.toDbIndex(slot);
        String table = "buyer_order_index_" + OrderGeneConstants.toTableIndex(slot);
        return new RoutedTarget(buyerDataSources.get(ds), table);
    }

    public RoutedTarget routeSellerIndex(long sellerId) {
        int slot = OrderGeneConstants.geneFromSellerId(sellerId);
        String ds = "ds_seller_" + OrderGeneConstants.toDbIndex(slot);
        String table = "seller_order_index_" + OrderGeneConstants.toTableIndex(slot);
        return new RoutedTarget(sellerDataSources.get(ds), table);
    }

    @PreDestroy
    public void close() {
        closeAll(orderDataSources);
        closeAll(buyerDataSources);
        closeAll(sellerDataSources);
    }

    private void closeAll(Map<String, DataSource> map) {
        map.values().forEach(ds -> {
            if (ds instanceof HikariDataSource hikari) {
                hikari.close();
            }
        });
    }

    public record RoutedTarget(DataSource dataSource, String tableName) {
    }
}
