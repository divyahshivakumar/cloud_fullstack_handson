package com.ecommerce.service;

import com.ecommerce.domain.*;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.UnprocessableEntityException;
import com.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepo;
    private final CartRepository cartRepo;

    public OrderService(OrderRepository orderRepo, CartRepository cartRepo) {
        this.orderRepo = orderRepo;
        this.cartRepo = cartRepo;
    }

    @Transactional(readOnly = true)
    public OrderListResponse listOrders(String memberId, String status, int page, int limit) {
        List<Order> orders = status != null
                ? orderRepo.findAllByMemberIdAndStatus(memberId, OrderStatus.valueOf(status.toUpperCase()))
                : orderRepo.findAllByMemberId(memberId);

        int from = Math.min((page - 1) * limit, orders.size());
        int to   = Math.min(from + limit, orders.size());
        List<OrderResponse> items = orders.subList(from, to).stream().map(Mapper::order).toList();
        return new OrderListResponse(items, orders.size(), page, limit);
    }

    public OrderResponse createOrder(String memberId, OrderCreateRequest req) {
        Cart cart = cartRepo.findByMemberId(memberId)
                .orElseThrow(() -> new UnprocessableEntityException("Cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new UnprocessableEntityException("Cart has no items");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        String currency = "USD";

        for (CartItem ci : cart.getItems()) {
            if (ci.getUnitPrice() != null) {
                BigDecimal lineTotal = ci.getUnitPrice().getAmount()
                        .multiply(BigDecimal.valueOf(ci.getQuantity()));
                subtotal = subtotal.add(lineTotal);
                currency = ci.getUnitPrice().getCurrency();
                OrderItem oi = OrderItem.builder()
                        .productId(ci.getProductId())
                        .productName(ci.getProductName())
                        .quantity(ci.getQuantity())
                        .unitPrice(ci.getUnitPrice())
                        .lineTotal(new Money(lineTotal, currency))
                        .build();
                orderItems.add(oi);
            }
        }

        BigDecimal discAmt = cart.getDiscount() != null
                ? cart.getDiscount().getAmount() : BigDecimal.ZERO;
        BigDecimal totalAmt = subtotal.subtract(discAmt);

        Order order = Order.builder()
                .memberId(memberId)
                .status(OrderStatus.PENDING)
                .items(orderItems)
                .shippingAddress(Mapper.addressEntity(req.shippingAddress()))
                .billingAddress(req.billingAddress() != null
                        ? Mapper.addressEntity(req.billingAddress())
                        : Mapper.addressEntity(req.shippingAddress()))
                .subtotal(new Money(subtotal, currency))
                .discount(cart.getDiscount())
                .shippingCost(new Money(BigDecimal.ZERO, currency))
                .total(new Money(totalAmt, currency))
                .notes(req.notes())
                .build();

        orderItems.forEach(oi -> oi.setOrder(order));
        Order saved = orderRepo.save(order);

        // Clear cart after checkout
        cart.getItems().clear();
        cart.setAppliedCoupon(null);
        cart.setDiscount(null);
        cart.setRedeemedPoints(null);
        cartRepo.save(cart);

        return Mapper.order(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(String memberId, String orderId) {
        return Mapper.order(findOrThrow(memberId, orderId));
    }

    public OrderResponse modifyOrder(String memberId, String orderId, OrderUpdateRequest req) {
        Order order = findOrThrow(memberId, orderId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new UnprocessableEntityException("Only PENDING orders can be modified");
        }
        if (req.shippingAddress() != null) {
            order.setShippingAddress(Mapper.addressEntity(req.shippingAddress()));
        }
        if (req.notes() != null) order.setNotes(req.notes());
        return Mapper.order(orderRepo.save(order));
    }

    public OrderResponse confirmOrder(String memberId, String orderId) {
        Order order = findOrThrow(memberId, orderId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new UnprocessableEntityException("Order cannot be confirmed in status: " + order.getStatus());
        }
        order.setStatus(OrderStatus.CONFIRMED);
        return Mapper.order(orderRepo.save(order));
    }

    public OrderResponse cancelOrder(String memberId, String orderId, String reason) {
        Order order = findOrThrow(memberId, orderId);
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new UnprocessableEntityException("Cannot cancel a shipped or delivered order");
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelReason(reason);
        return Mapper.order(orderRepo.save(order));
    }

    public ReturnResponse returnOrder(String memberId, String orderId, ReturnRequest req) {
        Order order = findOrThrow(memberId, orderId);
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new UnprocessableEntityException("Only DELIVERED orders can be returned");
        }
        order.setStatus(OrderStatus.RETURNED);
        orderRepo.save(order);

        // Stub: full refund of order total
        return new ReturnResponse(
                "ret-" + orderId,
                orderId,
                "initiated",
                Mapper.money(order.getTotal()),
                Instant.now());
    }

    private Order findOrThrow(String memberId, String orderId) {
        return orderRepo.findById(orderId)
                .filter(o -> o.getMemberId().equals(memberId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }
}
