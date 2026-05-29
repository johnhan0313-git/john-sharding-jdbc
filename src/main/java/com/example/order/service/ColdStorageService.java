package com.example.order.service;

import com.example.order.entity.OrderMain;
import com.example.order.entity.StorageTier;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 模拟 OSS 冷存：归档后 main 从 MySQL 删除，详情从冷存读取。
 */
@Service
public class ColdStorageService {

    private final Map<Long, String> coldObjects = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public ColdStorageService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String archive(OrderMain order) {
        try {
            String uri = "oss://order-archive/buyer_id=%d/order_id=%d.json"
                    .formatted(order.getBuyerId(), order.getOrderId());
            coldObjects.put(order.getOrderId(), objectMapper.writeValueAsString(order));
            return uri;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("serialize order failed", e);
        }
    }

    public Optional<OrderMain> read(long orderId) {
        String json = coldObjects.get(orderId);
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, OrderMain.class));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("deserialize order failed", e);
        }
    }
}
