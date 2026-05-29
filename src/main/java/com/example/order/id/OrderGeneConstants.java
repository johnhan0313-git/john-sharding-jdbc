package com.example.order.id;

/**
 * order_id 位段（64 bit Long）:
 * <pre>
 * |---- 41 bit 时间戳 ----|---- 12 bit 序列 ----|---- 2 bit 基因 ----|
 *                                              ↑
 *                                    直接解码定位 2库×2表=4分片
 * </pre>
 */
public final class OrderGeneConstants {

    public static final int DB_COUNT = 2;
    public static final int TABLE_PER_DB = 2;
    public static final int SLOT_COUNT = DB_COUNT * TABLE_PER_DB;

    public static final int GENE_BITS = 2;
    public static final int GENE_MASK = (1 << GENE_BITS) - 1;

    public static final int SEQ_BITS = 12;
    public static final int SEQ_SHIFT = GENE_BITS;

    public static final long EPOCH = 1_700_000_000_000L;

    private OrderGeneConstants() {
    }

    public static int extractGene(long orderId) {
        return (int) (orderId & GENE_MASK);
    }

    public static int toDbIndex(int gene) {
        return gene / TABLE_PER_DB;
    }

    public static int toTableIndex(int gene) {
        return gene % TABLE_PER_DB;
    }

    public static int geneFromBuyerId(long buyerId) {
        return Math.floorMod(Long.hashCode(buyerId), SLOT_COUNT);
    }

    public static int geneFromSellerId(long sellerId) {
        return Math.floorMod(Long.hashCode(sellerId), SLOT_COUNT);
    }

    public static int slotFromId(long id) {
        return Math.floorMod(Long.hashCode(id), SLOT_COUNT);
    }
}
