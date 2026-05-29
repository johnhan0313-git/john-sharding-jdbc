package com.example.order.service;

import com.example.order.entity.BuyerOrderIndex;
import com.example.order.entity.SellerOrderIndex;
import com.example.order.entity.StorageTier;
import com.example.order.event.OrderCreatedEvent;
import com.example.order.mapper.BuyerOrderIndexRepository;
import com.example.order.mapper.SellerOrderIndexRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 模拟 CDC/MQ 消费者：异步维护 buyer/seller 索引投影。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderIndexConsumer {

    private final BuyerOrderIndexRepository buyerOrderIndexRepository;
    private final SellerOrderIndexRepository sellerOrderIndexRepository;

    @Async
    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("async index projection, orderId={}", event.getOrderId());

        buyerOrderIndexRepository.upsert(BuyerOrderIndex.builder()
                .buyerId(event.getBuyerId())
                .orderId(event.getOrderId())
                .status(event.getStatus())
                .itemTitle(event.getItemTitle())
                .itemPic(event.getItemPic())
                .totalAmount(event.getTotalAmount())
                .indexTier(StorageTier.HOT)
                .createTime(event.getCreateTime())
                .build());

        sellerOrderIndexRepository.upsert(SellerOrderIndex.builder()
                .sellerId(event.getSellerId())
                .orderId(event.getOrderId())
                .buyerId(event.getBuyerId())
                .status(event.getStatus())
                .totalAmount(event.getTotalAmount())
                .indexTier(StorageTier.HOT)
                .payTime(event.getCreateTime())
                .build());
    }
}
