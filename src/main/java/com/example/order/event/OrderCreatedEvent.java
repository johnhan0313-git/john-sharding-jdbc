package com.example.order.event;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
public class OrderCreatedEvent {

    long orderId;
    long buyerId;
    long sellerId;
    String status;
    String itemTitle;
    String itemPic;
    BigDecimal totalAmount;
    LocalDateTime createTime;
}
