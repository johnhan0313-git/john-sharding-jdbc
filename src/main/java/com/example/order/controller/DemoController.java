package com.example.order.controller;

import com.example.order.entity.OrderMain;
import com.example.order.entity.OrderRoute;
import com.example.order.service.ArchiveService;
import com.example.order.service.OrderQueryService;
import com.example.order.service.OrderWriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoController {

    private final OrderWriteService orderWriteService;
    private final OrderQueryService orderQueryService;
    private final ArchiveService archiveService;

    @PostMapping("/orders")
    public OrderMain createOrder(@RequestParam long buyerId,
                                 @RequestParam long sellerId,
                                 @RequestParam String itemTitle,
                                 @RequestParam(defaultValue = "99.00") BigDecimal amount) throws InterruptedException {
        OrderMain order = orderWriteService.createOrder(buyerId, sellerId, itemTitle, amount);
        Thread.sleep(200);
        return order;
    }

    @GetMapping("/buyer/{buyerId}/orders")
    public List<?> listBuyerOrders(@PathVariable long buyerId,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(defaultValue = "20") int limit) {
        return orderQueryService.listBuyerOrders(buyerId, status, limit);
    }

    @GetMapping("/seller/{sellerId}/orders")
    public List<?> listSellerOrders(@PathVariable long sellerId,
                                    @RequestParam(defaultValue = "20") int limit) {
        return orderQueryService.listSellerOrders(sellerId, limit);
    }

    @GetMapping("/orders/{orderId}")
    public OrderMain getDetail(@PathVariable long orderId,
                               @RequestParam(required = false) Long buyerId) {
        return orderQueryService.getOrderDetail(orderId, buyerId)
                .orElseThrow(() -> new IllegalArgumentException("order not found: " + orderId));
    }

    @GetMapping("/orders/{orderId}/routing")
    public Map<String, Object> explainRouting(@PathVariable long orderId) {
        return orderQueryService.explainRouting(orderId);
    }

    @PostMapping("/orders/{orderId}/archive/warm")
    public OrderRoute archiveWarm(@PathVariable long orderId) {
        return archiveService.archiveToWarm(orderId);
    }

    @PostMapping("/orders/{orderId}/archive/cold")
    public OrderRoute archiveCold(@PathVariable long orderId) {
        return archiveService.archiveToCold(orderId);
    }

    @GetMapping("/orders/{orderId}/route")
    public OrderRoute getRoute(@PathVariable long orderId) {
        return archiveService.getRoute(orderId)
                .orElseThrow(() -> new IllegalArgumentException("route not found: " + orderId));
    }
}
