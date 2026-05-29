package com.example.order.mapper;

import com.example.order.entity.OrderMain;
import com.example.order.entity.StorageTier;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderMainRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<OrderMain> ROW_MAPPER = (rs, rowNum) -> OrderMain.builder()
            .orderId(rs.getLong("order_id"))
            .buyerId(rs.getLong("buyer_id"))
            .sellerId(rs.getLong("seller_id"))
            .status(rs.getString("status"))
            .amount(rs.getBigDecimal("amount"))
            .itemTitle(rs.getString("item_title"))
            .itemPic(rs.getString("item_pic"))
            .detailJson(rs.getString("detail_json"))
            .storageTier(StorageTier.valueOf(rs.getString("storage_tier")))
            .createTime(rs.getTimestamp("create_time").toLocalDateTime())
            .updateTime(rs.getTimestamp("update_time").toLocalDateTime())
            .build();

    public void insert(OrderMain order) {
        jdbcTemplate.update("""
                INSERT INTO order_main
                (order_id, buyer_id, seller_id, status, amount, item_title, item_pic, detail_json,
                 storage_tier, create_time, update_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                order.getOrderId(),
                order.getBuyerId(),
                order.getSellerId(),
                order.getStatus(),
                order.getAmount(),
                order.getItemTitle(),
                order.getItemPic(),
                order.getDetailJson(),
                order.getStorageTier().name(),
                Timestamp.valueOf(order.getCreateTime()),
                Timestamp.valueOf(order.getUpdateTime()));
    }

    public Optional<OrderMain> findByOrderId(long orderId) {
        return jdbcTemplate.query("""
                        SELECT order_id, buyer_id, seller_id, status, amount, item_title, item_pic, detail_json,
                               storage_tier, create_time, update_time
                        FROM order_main
                        WHERE order_id = ?
                        """,
                ROW_MAPPER,
                orderId).stream().findFirst();
    }

    public void updateTier(long orderId, StorageTier tier, String detailJson) {
        jdbcTemplate.update("""
                UPDATE order_main
                SET storage_tier = ?, detail_json = ?, update_time = CURRENT_TIMESTAMP
                WHERE order_id = ?
                """,
                tier.name(),
                detailJson,
                orderId);
    }

    public void deleteByOrderId(long orderId) {
        jdbcTemplate.update("DELETE FROM order_main WHERE order_id = ?", orderId);
    }
}
