package com.example.order.service;

import com.example.order.entity.OrderMain;
import com.example.order.entity.OrderRoute;
import com.example.order.entity.StorageTier;
import com.example.order.mapper.BuyerOrderIndexRepository;
import com.example.order.mapper.OrderMainRepository;
import com.example.order.mapper.OrderRouteRepository;
import com.example.order.mapper.SellerOrderIndexRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 演示热 → 温 → 冷 归档流程。
 */
@Service
@RequiredArgsConstructor
public class ArchiveService {

    private final OrderMainRepository orderMainRepository;
    private final OrderRouteRepository orderRouteRepository;
    private final BuyerOrderIndexRepository buyerOrderIndexRepository;
    private final SellerOrderIndexRepository sellerOrderIndexRepository;
    private final ColdStorageService coldStorageService;

    @Transactional
    public OrderRoute archiveToWarm(long orderId) {
        OrderMain order = orderMainRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("order not found: " + orderId));

        orderMainRepository.updateTier(orderId, StorageTier.WARM, order.getDetailJson());
        buyerOrderIndexRepository.updateTier(order.getBuyerId(), orderId, StorageTier.WARM);
        sellerOrderIndexRepository.updateTier(order.getSellerId(), orderId, StorageTier.WARM);

        OrderRoute route = OrderRoute.builder()
                .orderId(orderId)
                .buyerId(order.getBuyerId())
                .sellerId(order.getSellerId())
                .storageTier(StorageTier.WARM)
                .mainLoc(orderRouteRepository.findByOrderId(orderId).map(OrderRoute::getMainLoc).orElse("warm.main"))
                .coldUri(null)
                .updatedAt(LocalDateTime.now())
                .build();
        orderRouteRepository.upsert(route);
        return route;
    }

    @Transactional
    public OrderRoute archiveToCold(long orderId) {
        OrderMain order = orderMainRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("order not found: " + orderId));

        String coldUri = coldStorageService.archive(order);

        orderMainRepository.deleteByOrderId(orderId);
        buyerOrderIndexRepository.delete(order.getBuyerId(), orderId);
        sellerOrderIndexRepository.delete(order.getSellerId(), orderId);

        OrderRoute route = OrderRoute.builder()
                .orderId(orderId)
                .buyerId(order.getBuyerId())
                .sellerId(order.getSellerId())
                .storageTier(StorageTier.COLD)
                .mainLoc(null)
                .coldUri(coldUri)
                .updatedAt(LocalDateTime.now())
                .build();
        orderRouteRepository.upsert(route);
        return route;
    }

    public Optional<OrderRoute> getRoute(long orderId) {
        return orderRouteRepository.findByOrderId(orderId);
    }
}
