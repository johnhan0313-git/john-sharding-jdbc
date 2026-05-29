package com.example.order.sharding;

import com.example.order.id.OrderGeneConstants;
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;

import java.util.Collection;
import java.util.Properties;

/**
 * order_main / order_route：从 order_id 低位解码基因定位库。
 */
public class OrderGeneDbShardingAlgorithm implements StandardShardingAlgorithm<Long> {

    @Override
    public String doSharding(Collection<String> availableTargetNames, PreciseShardingValue<Long> shardingValue) {
        int gene = OrderGeneConstants.extractGene(shardingValue.getValue());
        int dbIndex = OrderGeneConstants.toDbIndex(gene);
        String suffix = "_" + dbIndex;
        return availableTargetNames.stream()
                .filter(name -> name.endsWith(suffix))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No datasource for orderId=%d, gene=%d".formatted(shardingValue.getValue(), gene)));
    }

    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, RangeShardingValue<Long> rangeValue) {
        return availableTargetNames;
    }

    @Override
    public void init(Properties props) {
    }
}
