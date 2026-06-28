package com.ecommerce.dto;

import com.ecommerce.domain.Address;
import com.ecommerce.domain.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

// ── Auth ──────────────────────────────────────────────────────────────────────

public class Dtos {

    public record LoginRequest(
            String email,
            String password) {}

    public record AuthTokenResponse(
            String accessToken,
            String tokenType,
            long expiresIn,
            String refreshToken) {}

    // ── Members ────────────────────────────────────────────────────────────────

    public record MemberCreateRequest(
            String email,
            String password,
            String firstName,
            String lastName,
            String phone) {}

    public record MemberUpdateRequest(
            String firstName,
            String lastName,
            String phone,
            AddressDto address) {}

    public record MemberResponse(
            String id,
            String email,
            String firstName,
            String lastName,
            String type,
            String phone,
            AddressDto address,
            Instant createdAt) {}

    public record RoleEntitlementResponse(
            List<String> roles,
            List<String> entitlements) {}

    // ── Shared value objects ───────────────────────────────────────────────────

    public record AddressDto(
            String line1,
            String line2,
            String city,
            String state,
            String postalCode,
            String country) {}

    public record MoneyDto(
            BigDecimal amount,
            String currency) {}

    // ── Stores ─────────────────────────────────────────────────────────────────

    public record StoreCreateRequest(
            String name,
            String description,
            String currency) {}

    public record StoreResponse(
            String id,
            String name,
            String description,
            String currency,
            Instant createdAt) {}

    public record StoreListResponse(
            List<StoreResponse> items,
            long total,
            int page,
            int limit) {}

    public record StorePolicyDto(
            Integer returnWindowDays,
            Boolean allowGuestCheckout,
            Boolean taxIncluded,
            String shippingPolicy) {}

    // ── Catalogs ───────────────────────────────────────────────────────────────

    public record CatalogCreateRequest(
            String name,
            String description,
            String entitlementGroup) {}

    public record CatalogResponse(
            String id,
            String name,
            String description,
            String entitlementGroup,
            Instant createdAt) {}

    public record CatalogListResponse(
            List<CatalogResponse> items,
            long total) {}

    // ── Products ───────────────────────────────────────────────────────────────

    public record ProductResponse(
            String id,
            String name,
            String description,
            String brand,
            String category,
            MoneyDto price,
            MoneyDto salePrice,
            Boolean onSale,
            List<String> crossSellProductIds,
            List<String> upSellProductIds,
            Integer stockQuantity,
            List<String> imageUrls) {}

    public record ProductListResponse(
            List<ProductResponse> items,
            long total,
            int page,
            int limit) {}

    // ── Cart ───────────────────────────────────────────────────────────────────

    public record CartItemRequest(
            String productId,
            int quantity) {}

    public record UpdateQuantityRequest(
            int quantity) {}

    public record CouponRequest(
            String couponCode,
            Integer giftPoints) {}

    public record CartItemResponse(
            String id,
            String productId,
            String productName,
            int quantity,
            MoneyDto unitPrice,
            MoneyDto lineTotal) {}

    public record CartResponse(
            String id,
            List<CartItemResponse> items,
            MoneyDto subtotal,
            MoneyDto discount,
            MoneyDto total,
            String appliedCoupon,
            Integer redeemedPoints) {}

    // ── Orders ─────────────────────────────────────────────────────────────────

    public record OrderCreateRequest(
            AddressDto shippingAddress,
            AddressDto billingAddress,
            PaymentMethodRefDto paymentMethod,
            String shippingRateId,
            String notes) {}

    public record OrderUpdateRequest(
            AddressDto shippingAddress,
            String notes) {}

    public record CancelOrderRequest(String reason) {}

    public record ReturnItemDto(String productId, int quantity) {}

    public record ReturnRequest(
            List<ReturnItemDto> items,
            String reason) {}

    public record ReturnResponse(
            String returnId,
            String orderId,
            String status,
            MoneyDto refundAmount,
            Instant createdAt) {}

    public record OrderItemResponse(
            String productId,
            String productName,
            int quantity,
            MoneyDto unitPrice,
            MoneyDto lineTotal) {}

    public record OrderResponse(
            String id,
            String status,
            List<OrderItemResponse> items,
            AddressDto shippingAddress,
            AddressDto billingAddress,
            MoneyDto subtotal,
            MoneyDto discount,
            MoneyDto shippingCost,
            MoneyDto total,
            String paymentId,
            String shipmentId,
            Instant createdAt,
            Instant updatedAt) {}

    public record OrderListResponse(
            List<OrderResponse> items,
            long total,
            int page,
            int limit) {}

    // ── Payments ───────────────────────────────────────────────────────────────

    public record PaymentMethodRefDto(
            String type,
            String token) {}

    public record PaymentRequest(
            String orderId,
            PaymentMethodRefDto method,
            String gatewayId) {}

    public record PaymentResponse(
            String id,
            String orderId,
            String status,
            MoneyDto amount,
            String gatewayReference,
            Instant paidAt) {}

    public record RefundRequest(
            MoneyDto amount,
            String reason) {}

    public record RefundResponse(
            String refundId,
            String paymentId,
            String status,
            MoneyDto amount,
            Instant createdAt) {}

    public record WalletResponse(
            MoneyDto balance,
            int giftPoints,
            MoneyDto pointsValue) {}

    // ── Shipping ───────────────────────────────────────────────────────────────

    public record ShipmentItemDto(String productId, int quantity) {}

    public record ShippingRateRequest(
            AddressDto destination,
            List<ShipmentItemDto> items) {}

    public record ShippingRateDto(
            String id,
            String carrier,
            String service,
            MoneyDto rate,
            int estimatedDeliveryDays) {}

    public record ShippingRateResponse(List<ShippingRateDto> rates) {}

    public record ShipmentResponse(
            String id,
            String orderId,
            String carrier,
            String trackingNumber,
            String status,
            String estimatedDelivery,
            Instant shippedAt) {}

    public record ReturnShipmentRequest(
            String returnId,
            AddressDto pickupAddress) {}

    // ── Error ──────────────────────────────────────────────────────────────────

    public record ErrorResponse(
            String code,
            String message,
            List<String> details) {}
}
