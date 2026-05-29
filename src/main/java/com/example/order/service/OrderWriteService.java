package com.example.order.service;

import com.example.order.entity.*;
import com.example.order.event.OrderCreatedEvent;
import com.example.order.id.OrderGeneConstants;
import com.example.order.id.OrderIdGenerator;
import com.example.order.mapper.OrderMainRepository;
import com.example.order.mapper.OrderRouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易写路径：只写 order_main + order_route（同步）。
 * buyer/seller 索引由异步消费者维护。
 */
@Service
@RequiredArgsConstructor
public class OrderWriteService {

    private final OrderIdGenerator orderIdGenerator;
    private final OrderMainRepository orderMainRepository;
    private final OrderRouteRepository orderRouteRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrderMain createOrder(long buyerId, long sellerId, String itemTitle, BigDecimal amount) {
        long orderId = orderIdGenerator.nextOrderId(buyerId);
        LocalDateTime now = LocalDateTime.now();

        OrderMain order = OrderMain.builder()
                .orderId(orderId)
                .buyerId(buyerId)
                .sellerId(sellerId)
                .status("WAIT_PAY")
                .amount(amount)
                .itemTitle(itemTitle)
                .itemPic("https://img.example.com/pic.png")
                .detailJson("{\"sku\":\"demo\"}")
                .storageTier(StorageTier.HOT)
                .createTime(now)
                .updateTime(now)
                .build();

        orderMainRepository.insert(order);

        int gene = OrderGeneConstants.extractGene(orderId);
        String mainLoc = "ds_order_%d.order_main_%d"
                .formatted(OrderGeneConstants.toDbIndex(gene), OrderGeneConstants.toTableIndex(gene));

        orderRouteRepository.upsert(OrderRoute.builder()
                .orderId(orderId)
                .buyerId(buyerId)
                .sellerId(sellerId)
                .storageTier(StorageTier.HOT)
                .mainLoc(mainLoc)
                .coldUri(null)
                .updatedAt(now)
                .build());

        eventPublisher.publishEvent(OrderCreatedEvent.builder()
                .orderId(orderId)
                .buyerId(buyerId)
                .sellerId(sellerId)
                .status(order.getStatus())
                .itemTitle(itemTitle)
                .itemPic(order.getItemPic())
                .totalAmount(amount)
                .createTime(now)
                .build());

        return order;
    }
}
