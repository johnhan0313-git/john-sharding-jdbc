package com.example.order.service;

import com.example.order.entity.BuyerOrderIndex;
import com.example.order.entity.OrderMain;
import com.example.order.entity.OrderRoute;
import com.example.order.entity.SellerOrderIndex;
import com.example.order.entity.StorageTier;
import com.example.order.id.OrderGeneConstants;
import com.example.order.id.OrderIdGenerator;
import com.example.order.mapper.BuyerOrderIndexRepository;
import com.example.order.mapper.OrderMainRepository;
import com.example.order.mapper.OrderRouteRepository;
import com.example.order.mapper.SellerOrderIndexRepository;
import com.example.order.sharding.PhysicalDataSourceRegistry;
import com.example.order.sharding.ShardJdbcSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final BuyerOrderIndexRepository buyerOrderIndexRepository;
    private final SellerOrderIndexRepository sellerOrderIndexRepository;
    private final OrderMainRepository orderMainRepository;
    private final OrderRouteRepository orderRouteRepository;
    private final ColdStorageService coldStorageService;
    private final OrderIdGenerator orderIdGenerator;
    private final ShardJdbcSupport shardJdbcSupport;

    public List<BuyerOrderIndex> listBuyerOrders(long buyerId, String status, int limit) {
        return buyerOrderIndexRepository.listByCursor(buyerId, status, limit);
    }

    public List<SellerOrderIndex> listSellerOrders(long sellerId, int limit) {
        return sellerOrderIndexRepository.listBySeller(sellerId, limit);
    }

    /**
     * 详情查询：优先 route 定 tier；HOT/WARM 读 main；COLD 读冷存。
     * 若 route 不存在，回退到 order_id 基因解码直查 main（热数据场景）。
     */
    public Optional<OrderMain> getOrderDetail(long orderId, Long expectedBuyerId) {
        Optional<OrderRoute> routeOpt = orderRouteRepository.findByOrderId(orderId);
        if (routeOpt.isPresent()) {
            OrderRoute route = routeOpt.get();
            if (expectedBuyerId != null && !route.getBuyerId().equals(expectedBuyerId)) {
                return Optional.empty();
            }
            return switch (route.getStorageTier()) {
                case HOT, WARM -> orderMainRepository.findByOrderId(orderId);
                case COLD -> coldStorageService.read(orderId);
            };
        }
        return orderMainRepository.findByOrderId(orderId);
    }

    public Map<String, Object> explainRouting(long orderId) {
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("geneExplain", orderIdGenerator.explain(orderId));

        int gene = OrderGeneConstants.extractGene(orderId);
        result.put("gene", gene);
        PhysicalDataSourceRegistry.RoutedTarget mainTarget = shardJdbcSupport.explainOrder(orderId);
        result.put("mainDataSource", mainTarget.dataSource().getClass().getSimpleName());
        result.put("mainTable", mainTarget.tableName());
        PhysicalDataSourceRegistry.RoutedTarget routeTarget = shardJdbcSupport.explainOrderRoute(orderId);
        result.put("routeTable", routeTarget.tableName());

        orderRouteRepository.findByOrderId(orderId).ifPresent(route -> {
            result.put("routeTier", route.getStorageTier());
            result.put("routeMainLoc", route.getMainLoc());
            result.put("routeColdUri", route.getColdUri());
        });
        return result;
    }
}
