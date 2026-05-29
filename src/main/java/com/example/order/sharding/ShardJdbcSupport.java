package com.example.order.sharding;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.List;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class ShardJdbcSupport {

    private final PhysicalDataSourceRegistry registry;

    public void updateOrder(long orderId, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeOrder(orderId);
        new JdbcTemplate(target.dataSource()).update(sql.formatted(target.tableName()), args);
    }

    public void updateOrderRoute(long orderId, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeOrderRoute(orderId);
        new JdbcTemplate(target.dataSource()).update(sql.formatted(target.tableName()), args);
    }

    public void updateBuyer(long buyerId, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeBuyerIndex(buyerId);
        new JdbcTemplate(target.dataSource()).update(sql.formatted(target.tableName()), args);
    }

    public void updateSeller(long sellerId, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeSellerIndex(sellerId);
        new JdbcTemplate(target.dataSource()).update(sql.formatted(target.tableName()), args);
    }

    public <T> List<T> queryOrder(long orderId, RowMapper<T> mapper, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeOrder(orderId);
        return new JdbcTemplate(target.dataSource()).query(sql.formatted(target.tableName()), mapper, args);
    }

    public <T> List<T> queryOrderRoute(long orderId, RowMapper<T> mapper, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeOrderRoute(orderId);
        return new JdbcTemplate(target.dataSource()).query(sql.formatted(target.tableName()), mapper, args);
    }

    public <T> List<T> queryBuyer(long buyerId, RowMapper<T> mapper, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeBuyerIndex(buyerId);
        return new JdbcTemplate(target.dataSource()).query(sql.formatted(target.tableName()), mapper, args);
    }

    public <T> List<T> querySeller(long sellerId, RowMapper<T> mapper, String sql, Object... args) {
        PhysicalDataSourceRegistry.RoutedTarget target = registry.routeSellerIndex(sellerId);
        return new JdbcTemplate(target.dataSource()).query(sql.formatted(target.tableName()), mapper, args);
    }

    public PhysicalDataSourceRegistry.RoutedTarget explainOrder(long orderId) {
        return registry.routeOrder(orderId);
    }

    public PhysicalDataSourceRegistry.RoutedTarget explainOrderRoute(long orderId) {
        return registry.routeOrderRoute(orderId);
    }

    public PhysicalDataSourceRegistry.RoutedTarget explainBuyer(long buyerId) {
        return registry.routeBuyerIndex(buyerId);
    }

    public DataSource anyDataSource() {
        return registry.getOrderDataSources().values().iterator().next();
    }
}
