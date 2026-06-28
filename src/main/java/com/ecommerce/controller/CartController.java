package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@Tag(name = "Cart", description = "Shopping cart operations")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "Get current cart")
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal String memberId) {
        return ResponseEntity.ok(cartService.getCart(memberId));
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart")
    public ResponseEntity<CartResponse> addItem(@AuthenticationPrincipal String memberId,
                                                 @RequestBody CartItemRequest req) {
        return ResponseEntity.ok(cartService.addItem(memberId, req));
    }

    @PatchMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity")
    public ResponseEntity<CartResponse> updateItem(@AuthenticationPrincipal String memberId,
                                                    @PathVariable String itemId,
                                                    @RequestBody UpdateQuantityRequest req) {
        return ResponseEntity.ok(cartService.updateItem(memberId, itemId, req.quantity()));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<CartResponse> removeItem(@AuthenticationPrincipal String memberId,
                                                    @PathVariable String itemId) {
        return ResponseEntity.ok(cartService.removeItem(memberId, itemId));
    }

    @PostMapping("/coupons")
    @Operation(summary = "Apply coupon or redeem gift points")
    public ResponseEntity<CartResponse> applyCoupon(@AuthenticationPrincipal String memberId,
                                                     @RequestBody CouponRequest req) {
        return ResponseEntity.ok(cartService.applyCoupon(memberId, req));
    }
}
