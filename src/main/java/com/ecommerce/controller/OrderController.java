package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@Tag(name = "Orders", description = "Order lifecycle — create, modify, confirm, cancel, return")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "List orders (order history)")
    public ResponseEntity<OrderListResponse> listOrders(
            @AuthenticationPrincipal String memberId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(orderService.listOrders(memberId, status, page, limit));
    }

    @PostMapping
    @Operation(summary = "Create (checkout) an order from the cart")
    public ResponseEntity<OrderResponse> createOrder(@AuthenticationPrincipal String memberId,
                                                      @RequestBody OrderCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(memberId, req));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order details")
    public ResponseEntity<OrderResponse> getOrder(@AuthenticationPrincipal String memberId,
                                                   @PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrder(memberId, orderId));
    }

    @PatchMapping("/{orderId}")
    @Operation(summary = "Modify an order (before confirmation)")
    public ResponseEntity<OrderResponse> modifyOrder(@AuthenticationPrincipal String memberId,
                                                      @PathVariable String orderId,
                                                      @RequestBody OrderUpdateRequest req) {
        return ResponseEntity.ok(orderService.modifyOrder(memberId, orderId, req));
    }

    @PostMapping("/{orderId}/confirm")
    @Operation(summary = "Confirm an order")
    public ResponseEntity<OrderResponse> confirmOrder(@AuthenticationPrincipal String memberId,
                                                       @PathVariable String orderId) {
        return ResponseEntity.ok(orderService.confirmOrder(memberId, orderId));
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel an order")
    public ResponseEntity<OrderResponse> cancelOrder(@AuthenticationPrincipal String memberId,
                                                      @PathVariable String orderId,
                                                      @RequestBody(required = false) CancelOrderRequest req) {
        String reason = req != null ? req.reason() : null;
        return ResponseEntity.ok(orderService.cancelOrder(memberId, orderId, reason));
    }

    @PostMapping("/{orderId}/return")
    @Operation(summary = "Initiate a return for an order")
    public ResponseEntity<ReturnResponse> returnOrder(@AuthenticationPrincipal String memberId,
                                                       @PathVariable String orderId,
                                                       @RequestBody ReturnRequest req) {
        return ResponseEntity.ok(orderService.returnOrder(memberId, orderId, req));
    }
}
