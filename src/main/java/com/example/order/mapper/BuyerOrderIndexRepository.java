package com.example.order.mapper;

import com.example.order.entity.BuyerOrderIndex;
import com.example.order.entity.StorageTier;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class BuyerOrderIndexRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<BuyerOrderIndex> ROW_MAPPER = (rs, rowNum) -> BuyerOrderIndex.builder()
            .buyerId(rs.getLong("buyer_id"))
            .orderId(rs.getLong("order_id"))
            .status(rs.getString("status"))
            .itemTitle(rs.getString("item_title"))
            .itemPic(rs.getString("item_pic"))
            .totalAmount(rs.getBigDecimal("total_amount"))
            .indexTier(StorageTier.valueOf(rs.getString("index_tier")))
            .createTime(rs.getTimestamp("create_time").toLocalDateTime())
            .build();

    public void upsert(BuyerOrderIndex index) {
        jdbcTemplate.update("""
                MERGE INTO buyer_order_index
                (buyer_id, order_id, status, item_title, item_pic, total_amount, index_tier, create_time)
                KEY (buyer_id, order_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                index.getBuyerId(),
                index.getOrderId(),
                index.getStatus(),
                index.getItemTitle(),
                index.getItemPic(),
                index.getTotalAmount(),
                index.getIndexTier().name(),
                Timestamp.valueOf(index.getCreateTime()));
    }

    public List<BuyerOrderIndex> listByCursor(long buyerId, String status, int limit) {
        String sql = """
                SELECT buyer_id, order_id, status, item_title, item_pic, total_amount, index_tier, create_time
                FROM buyer_order_index
                WHERE buyer_id = ?
                """;
        if (status != null && !status.isBlank()) {
            sql += " AND status = ?";
            return jdbcTemplate.query(sql + " ORDER BY create_time DESC, order_id DESC LIMIT ?",
                    ROW_MAPPER, buyerId, status, limit);
        }
        return jdbcTemplate.query(sql + " ORDER BY create_time DESC, order_id DESC LIMIT ?",
                ROW_MAPPER, buyerId, limit);
    }

    public void delete(long buyerId, long orderId) {
        jdbcTemplate.update("DELETE FROM buyer_order_index WHERE buyer_id = ? AND order_id = ?",
                buyerId, orderId);
    }

    public void updateTier(long buyerId, long orderId, StorageTier tier) {
        jdbcTemplate.update("""
                UPDATE buyer_order_index SET index_tier = ? WHERE buyer_id = ? AND order_id = ?
                """, tier.name(), buyerId, orderId);
    }
}
