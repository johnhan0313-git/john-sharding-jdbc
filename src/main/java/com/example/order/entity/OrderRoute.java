package com.example.order.entity;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderRoute {

    private Long orderId;
    private Long buyerId;
    private Long sellerId;
    private StorageTier storageTier;
    private String mainLoc;
    private String coldUri;
    private LocalDateTime updatedAt;
}
