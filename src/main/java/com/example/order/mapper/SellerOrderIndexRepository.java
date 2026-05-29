package com.example.order.mapper;

import com.example.order.entity.SellerOrderIndex;
import com.example.order.entity.StorageTier;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class SellerOrderIndexRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<SellerOrderIndex> ROW_MAPPER = (rs, rowNum) -> SellerOrderIndex.builder()
            .sellerId(rs.getLong("seller_id"))
            .orderId(rs.getLong("order_id"))
            .buyerId(rs.getLong("buyer_id"))
            .status(rs.getString("status"))
            .totalAmount(rs.getBigDecimal("total_amount"))
            .indexTier(StorageTier.valueOf(rs.getString("index_tier")))
            .payTime(rs.getTimestamp("pay_time") != null ? rs.getTimestamp("pay_time").toLocalDateTime() : null)
            .build();

    public void upsert(SellerOrderIndex index) {
        jdbcTemplate.update("""
                MERGE INTO seller_order_index
                (seller_id, order_id, buyer_id, status, total_amount, index_tier, pay_time)
                KEY (seller_id, order_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                index.getSellerId(),
                index.getOrderId(),
                index.getBuyerId(),
                index.getStatus(),
                index.getTotalAmount(),
                index.getIndexTier().name(),
                index.getPayTime() == null ? null : Timestamp.valueOf(index.getPayTime()));
    }

    public List<SellerOrderIndex> listBySeller(long sellerId, int limit) {
        return jdbcTemplate.query("""
                        SELECT seller_id, order_id, buyer_id, status, total_amount, index_tier, pay_time
                        FROM seller_order_index
                        WHERE seller_id = ?
                        ORDER BY pay_time DESC NULLS LAST, order_id DESC
                        LIMIT ?
                        """,
                ROW_MAPPER,
                sellerId,
                limit);
    }

    public void delete(long sellerId, long orderId) {
        jdbcTemplate.update("DELETE FROM seller_order_index WHERE seller_id = ? AND order_id = ?",
                sellerId, orderId);
    }

    public void updateTier(long sellerId, long orderId, StorageTier tier) {
        jdbcTemplate.update("""
                UPDATE seller_order_index SET index_tier = ? WHERE seller_id = ? AND order_id = ?
                """, tier.name(), sellerId, orderId);
    }
}
