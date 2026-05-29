package com.example.order.entity;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderMain {

    private Long orderId;
    private Long buyerId;
    private Long sellerId;
    private String status;
    private BigDecimal amount;
    private String itemTitle;
    private String itemPic;
    private String detailJson;
    private StorageTier storageTier;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
