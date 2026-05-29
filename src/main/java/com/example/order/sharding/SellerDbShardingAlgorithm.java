package com.example.order.sharding;

import com.example.order.id.OrderGeneConstants;
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;

import java.util.Collection;
import java.util.Properties;

public class SellerDbShardingAlgorithm implements StandardShardingAlgorithm<Long> {

    @Override
    public String doSharding(Collection<String> availableTargetNames, PreciseShardingValue<Long> shardingValue) {
        int slot = OrderGeneConstants.geneFromSellerId(shardingValue.getValue());
        int dbIndex = OrderGeneConstants.toDbIndex(slot);
        String suffix = "_" + dbIndex;
        return availableTargetNames.stream()
                .filter(name -> name.endsWith(suffix))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No seller ds for sellerId=" + shardingValue.getValue()));
    }

    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, RangeShardingValue<Long> rangeValue) {
        return availableTargetNames;
    }

    @Override
    public void init(Properties props) {
    }
}
