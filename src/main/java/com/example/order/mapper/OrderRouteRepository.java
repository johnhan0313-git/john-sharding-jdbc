package com.example.order.mapper;

import com.example.order.entity.OrderRoute;
import com.example.order.entity.StorageTier;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRouteRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<OrderRoute> ROW_MAPPER = (rs, rowNum) -> OrderRoute.builder()
            .orderId(rs.getLong("order_id"))
            .buyerId(rs.getLong("buyer_id"))
            .sellerId(rs.getLong("seller_id"))
            .storageTier(StorageTier.valueOf(rs.getString("storage_tier")))
            .mainLoc(rs.getString("main_loc"))
            .coldUri(rs.getString("cold_uri"))
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build();

    public void upsert(OrderRoute route) {
        jdbcTemplate.update("""
                MERGE INTO order_route (order_id, buyer_id, seller_id, storage_tier, main_loc, cold_uri, updated_at)
                KEY (order_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                route.getOrderId(),
                route.getBuyerId(),
                route.getSellerId(),
                route.getStorageTier().name(),
                route.getMainLoc(),
                route.getColdUri(),
                Timestamp.valueOf(route.getUpdatedAt()));
    }

    public Optional<OrderRoute> findByOrderId(long orderId) {
        return jdbcTemplate.query("""
                        SELECT order_id, buyer_id, seller_id, storage_tier, main_loc, cold_uri, updated_at
                        FROM order_route
                        WHERE order_id = ?
                        """,
                ROW_MAPPER,
                orderId).stream().findFirst();
    }
}
