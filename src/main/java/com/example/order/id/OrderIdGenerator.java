package com.example.order.id;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 基因发号器：把 buyer 维度的 slot 嵌入 order_id 低位，后续仅凭 order_id 即可定位库表。
 */
@Component
public class OrderIdGenerator {

    private final AtomicInteger sequence = new AtomicInteger(0);

    public long nextOrderId(long buyerId) {
        int gene = OrderGeneConstants.geneFromBuyerId(buyerId);
        int seq = sequence.incrementAndGet() & ((1 << OrderGeneConstants.SEQ_BITS) - 1);
        long timestamp = System.currentTimeMillis() - OrderGeneConstants.EPOCH;
        return (timestamp << (OrderGeneConstants.SEQ_BITS + OrderGeneConstants.GENE_BITS))
                | ((long) seq << OrderGeneConstants.GENE_BITS)
                | gene;
    }

    public String explain(long orderId) {
        int gene = OrderGeneConstants.extractGene(orderId);
        return "orderId=%d, gene=%d, db=ds_order_%d, table=order_main_%d"
                .formatted(
                        orderId,
                        gene,
                        OrderGeneConstants.toDbIndex(gene),
                        OrderGeneConstants.toTableIndex(gene)
                );
    }
}
