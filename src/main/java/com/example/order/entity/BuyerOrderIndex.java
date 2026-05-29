package com.example.order.entity;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BuyerOrderIndex {

    private Long buyerId;
    private Long orderId;
    private String status;
    private String itemTitle;
    private String itemPic;
    private BigDecimal totalAmount;
    private StorageTier indexTier;
    private LocalDateTime createTime;
}
