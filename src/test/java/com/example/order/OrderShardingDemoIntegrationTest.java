package com.example.order;

import com.example.order.entity.OrderMain;
import com.example.order.entity.StorageTier;
import com.example.order.service.ArchiveService;
import com.example.order.service.OrderQueryService;
import com.example.order.service.OrderWriteService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrderShardingDemoIntegrationTest {

    @BeforeAll
    static void initSchema() {
        com.example.order.config.PhysicalSchemaInitializer.initAll();
    }

    @Autowired
    private OrderWriteService orderWriteService;

    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    private ArchiveService archiveService;

    @Test
    void geneSharding_indexProjection_routeAndColdArchive() throws Exception {
        OrderMain order = orderWriteService.createOrder(10001L, 20001L, "测试手机壳", new BigDecimal("88.00"));
        Thread.sleep(300);

        assertThat(order.getOrderId()).isPositive();

        var routing = orderQueryService.explainRouting(order.getOrderId());
        assertThat(routing).containsKeys("gene", "mainTable", "routeTable");

        List<?> buyerList = orderQueryService.listBuyerOrders(10001L, null, 10);
        assertThat(buyerList).isNotEmpty();

        List<?> sellerList = orderQueryService.listSellerOrders(20001L, 10);
        assertThat(sellerList).isNotEmpty();

        OrderMain hotDetail = orderQueryService.getOrderDetail(order.getOrderId(), 10001L).orElseThrow();
        assertThat(hotDetail.getItemTitle()).isEqualTo("测试手机壳");

        archiveService.archiveToWarm(order.getOrderId());
        assertThat(archiveService.getRoute(order.getOrderId()).orElseThrow().getStorageTier())
                .isEqualTo(StorageTier.WARM);

        archiveService.archiveToCold(order.getOrderId());
        assertThat(archiveService.getRoute(order.getOrderId()).orElseThrow().getStorageTier())
                .isEqualTo(StorageTier.COLD);
        assertThat(orderQueryService.listBuyerOrders(10001L, null, 10)).isEmpty();

        OrderMain coldDetail = orderQueryService.getOrderDetail(order.getOrderId(), 10001L).orElseThrow();
        assertThat(coldDetail.getItemTitle()).isEqualTo("测试手机壳");
    }
}
