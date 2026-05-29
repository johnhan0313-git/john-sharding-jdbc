package com.example.order.sharding;

import com.example.order.id.OrderGeneConstants;
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;

import java.util.Collection;
import java.util.Properties;

public class OrderGeneTableShardingAlgorithm implements StandardShardingAlgorithm<Long> {

    @Override
    public String doSharding(Collection<String> availableTargetNames, PreciseShardingValue<Long> shardingValue) {
        int gene = OrderGeneConstants.extractGene(shardingValue.getValue());
        int tableIndex = OrderGeneConstants.toTableIndex(gene);
        String suffix = "_" + tableIndex;
        return availableTargetNames.stream()
                .filter(name -> name.endsWith(suffix))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No table for orderId=%d, gene=%d".formatted(shardingValue.getValue(), gene)));
    }

    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, RangeShardingValue<Long> rangeValue) {
        return availableTargetNames;
    }

    @Override
    public void init(Properties props) {
    }
}
