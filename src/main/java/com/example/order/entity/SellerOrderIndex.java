package com.example.order.entity;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class SellerOrderIndex {

    private Long sellerId;
    private Long orderId;
    private Long buyerId;
    private String status;
    private BigDecimal totalAmount;
    private StorageTier indexTier;
    private LocalDateTime payTime;
}
