package com.ecommerce.service;

import com.ecommerce.domain.*;
import com.ecommerce.dto.Dtos.*;

import java.math.BigDecimal;

/**
 * Converts domain objects to DTO responses.
 */
public final class Mapper {

    private Mapper() {}

    public static MoneyDto money(Money m) {
        if (m == null) return null;
        return new MoneyDto(m.getAmount(), m.getCurrency());
    }

    public static AddressDto address(Address a) {
        if (a == null) return null;
        return new AddressDto(a.getLine1(), a.getLine2(), a.getCity(),
                a.getState(), a.getPostalCode(), a.getCountry());
    }

    public static Address addressEntity(AddressDto dto) {
        if (dto == null) return null;
        return new Address(dto.line1(), dto.line2(), dto.city(),
                dto.state(), dto.postalCode(), dto.country());
    }

    public static MemberResponse member(Member m) {
        return new MemberResponse(m.getId(), m.getEmail(), m.getFirstName(),
                m.getLastName(), m.getType().name().toLowerCase(),
                m.getPhone(), address(m.getAddress()), m.getCreatedAt());
    }

    public static StoreResponse store(Store s) {
        return new StoreResponse(s.getId(), s.getName(), s.getDescription(),
                s.getCurrency(), s.getCreatedAt());
    }

    public static StorePolicyDto policy(StorePolicy p) {
        if (p == null) return null;
        return new StorePolicyDto(p.getReturnWindowDays(), p.getAllowGuestCheckout(),
                p.getTaxIncluded(), p.getShippingPolicy());
    }

    public static CatalogResponse catalog(Catalog c) {
        return new CatalogResponse(c.getId(), c.getName(), c.getDescription(),
                c.getEntitlementGroup(), c.getCreatedAt());
    }

    public static ProductResponse product(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
                p.getBrand(), p.getCategory(), money(p.getPrice()), money(p.getSalePrice()),
                p.getOnSale(), p.getCrossSellProductIds(), p.getUpSellProductIds(),
                p.getStockQuantity(), p.getImageUrls());
    }

    public static CartItemResponse cartItem(CartItem ci) {
        Money unit = ci.getUnitPrice();
        MoneyDto line = unit == null ? null : new MoneyDto(
                unit.getAmount().multiply(BigDecimal.valueOf(ci.getQuantity())),
                unit.getCurrency());
        return new CartItemResponse(ci.getId(), ci.getProductId(), ci.getProductName(),
                ci.getQuantity(), money(unit), line);
    }

    public static OrderItemResponse orderItem(OrderItem oi) {
        return new OrderItemResponse(oi.getProductId(), oi.getProductName(),
                oi.getQuantity(), money(oi.getUnitPrice()), money(oi.getLineTotal()));
    }

    public static OrderResponse order(Order o) {
        var items = o.getItems().stream().map(Mapper::orderItem).toList();
        return new OrderResponse(o.getId(), o.getStatus().name().toLowerCase(), items,
                address(o.getShippingAddress()), address(o.getBillingAddress()),
                money(o.getSubtotal()), money(o.getDiscount()),
                money(o.getShippingCost()), money(o.getTotal()),
                o.getPaymentId(), o.getShipmentId(),
                o.getCreatedAt(), o.getUpdatedAt());
    }

    public static PaymentResponse payment(Payment p) {
        return new PaymentResponse(p.getId(), p.getOrderId(),
                p.getStatus().name().toLowerCase(), money(p.getAmount()),
                p.getGatewayReference(), p.getPaidAt());
    }

    public static ShipmentResponse shipment(Shipment s) {
        return new ShipmentResponse(s.getId(), s.getOrderId(), s.getCarrier(),
                s.getTrackingNumber(),
                s.getStatus().name().toLowerCase(),
                s.getEstimatedDelivery() != null ? s.getEstimatedDelivery().toString() : null,
                s.getShippedAt());
    }
}
