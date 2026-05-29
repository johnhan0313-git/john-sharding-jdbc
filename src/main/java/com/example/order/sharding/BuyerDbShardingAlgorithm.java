package com.example.order.sharding;

import com.example.order.id.OrderGeneConstants;
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;

import java.util.Collection;
import java.util.Properties;

/**
 * buyer_order_index：按 buyer_id hash 分库分表（与 order_id 基因无关）。
 */
public class BuyerDbShardingAlgorithm implements StandardShardingAlgorithm<Long> {

    @Override
    public String doSharding(Collection<String> availableTargetNames, PreciseShardingValue<Long> shardingValue) {
        int slot = OrderGeneConstants.geneFromBuyerId(shardingValue.getValue());
        int dbIndex = OrderGeneConstants.toDbIndex(slot);
        String suffix = "_" + dbIndex;
        return availableTargetNames.stream()
                .filter(name -> name.endsWith(suffix))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No buyer ds for buyerId=" + shardingValue.getValue()));
    }

    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, RangeShardingValue<Long> rangeValue) {
        return availableTargetNames;
    }

    @Override
    public void init(Properties props) {
    }
}
