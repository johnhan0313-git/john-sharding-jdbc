package com.example.order.mapper;

import com.example.order.entity.BuyerOrderIndex;
import com.example.order.entity.StorageTier;
import com.example.order.sharding.ShardJdbcSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class BuyerOrderIndexRepository {

    private final ShardJdbcSupport jdbc;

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
        jdbc.updateBuyer(index.getBuyerId(), """
                MERGE INTO %s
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
        if (status != null && !status.isBlank()) {
            return jdbc.queryBuyer(buyerId, ROW_MAPPER, """
                            SELECT buyer_id, order_id, status, item_title, item_pic, total_amount, index_tier, create_time
                            FROM %s
                            WHERE buyer_id = ? AND status = ?
                            ORDER BY create_time DESC, order_id DESC
                            LIMIT ?
                            """,
                    buyerId, status, limit);
        }
        return jdbc.queryBuyer(buyerId, ROW_MAPPER, """
                        SELECT buyer_id, order_id, status, item_title, item_pic, total_amount, index_tier, create_time
                        FROM %s
                        WHERE buyer_id = ?
                        ORDER BY create_time DESC, order_id DESC
                        LIMIT ?
                        """,
                buyerId, limit);
    }

    public void delete(long buyerId, long orderId) {
        jdbc.updateBuyer(buyerId, "DELETE FROM %s WHERE buyer_id = ? AND order_id = ?", buyerId, orderId);
    }

    public void updateTier(long buyerId, long orderId, StorageTier tier) {
        jdbc.updateBuyer(buyerId, "UPDATE %s SET index_tier = ? WHERE buyer_id = ? AND order_id = ?",
                tier.name(), buyerId, orderId);
    }
}
