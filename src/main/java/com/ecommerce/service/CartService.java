package com.ecommerce.service;

import com.ecommerce.domain.*;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.UnprocessableEntityException;
import com.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepo;
    private final CartItemRepository itemRepo;
    private final ProductRepository productRepo;
    private final WalletRepository walletRepo;

    public CartService(CartRepository cartRepo, CartItemRepository itemRepo,
                       ProductRepository productRepo, WalletRepository walletRepo) {
        this.cartRepo = cartRepo;
        this.itemRepo = itemRepo;
        this.productRepo = productRepo;
        this.walletRepo = walletRepo;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String memberId) {
        Cart cart = getOrCreateCart(memberId);
        return toResponse(cart);
    }

    public CartResponse addItem(String memberId, CartItemRequest req) {
        Cart cart = getOrCreateCart(memberId);
        Product product = productRepo.findById(req.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + req.productId()));

        // If item already in cart, increment quantity
        cart.getItems().stream()
                .filter(ci -> ci.getProductId().equals(req.productId()))
                .findFirst()
                .ifPresentOrElse(
                        ci -> ci.setQuantity(ci.getQuantity() + req.quantity()),
                        () -> {
                            CartItem ci = CartItem.builder()
                                    .cart(cart)
                                    .productId(product.getId())
                                    .productName(product.getName())
                                    .quantity(req.quantity())
                                    .unitPrice(product.getPrice())
                                    .build();
                            cart.getItems().add(ci);
                        });

        return toResponse(cartRepo.save(cart));
    }

    public CartResponse updateItem(String memberId, String itemId, int quantity) {
        Cart cart = getOrCreateCart(memberId);
        CartItem item = itemRepo.findById(itemId)
                .filter(ci -> ci.getCart().getId().equals(cart.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + itemId));
        item.setQuantity(quantity);
        return toResponse(cartRepo.save(cart));
    }

    public CartResponse removeItem(String memberId, String itemId) {
        Cart cart = getOrCreateCart(memberId);
        cart.getItems().removeIf(ci -> ci.getId().equals(itemId));
        return toResponse(cartRepo.save(cart));
    }

    public CartResponse applyCoupon(String memberId, CouponRequest req) {
        Cart cart = getOrCreateCart(memberId);

        if (req.giftPoints() != null && req.giftPoints() > 0) {
            Wallet wallet = walletRepo.findByMemberId(memberId)
                    .orElseThrow(() -> new UnprocessableEntityException("No wallet found for member"));
            if (wallet.getGiftPoints() < req.giftPoints()) {
                throw new UnprocessableEntityException("Insufficient gift points");
            }
            wallet.setGiftPoints(wallet.getGiftPoints() - req.giftPoints());
            walletRepo.save(wallet);

            // 1 point = $0.01 discount
            BigDecimal discountAmount = BigDecimal.valueOf(req.giftPoints()).movePointLeft(2);
            cart.setDiscount(new Money(discountAmount, "USD"));
            cart.setRedeemedPoints(req.giftPoints());
        }

        if (req.couponCode() != null) {
            // Stub: flat 10% discount for any coupon code
            cart.setAppliedCoupon(req.couponCode());
        }

        return toResponse(cartRepo.save(cart));
    }

    private Cart getOrCreateCart(String memberId) {
        return cartRepo.findByMemberId(memberId)
                .orElseGet(() -> cartRepo.save(
                        Cart.builder().memberId(memberId).items(new ArrayList<>()).build()));
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(Mapper::cartItem).toList();

        BigDecimal subtotalAmt = cart.getItems().stream()
                .filter(ci -> ci.getUnitPrice() != null)
                .map(ci -> ci.getUnitPrice().getAmount().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String currency = cart.getItems().isEmpty() ? "USD"
                : cart.getItems().get(0).getUnitPrice() != null
                    ? cart.getItems().get(0).getUnitPrice().getCurrency() : "USD";

        MoneyDto subtotal = new MoneyDto(subtotalAmt, currency);
        MoneyDto discount = Mapper.money(cart.getDiscount());
        BigDecimal discAmt = discount != null ? discount.amount() : BigDecimal.ZERO;
        MoneyDto total = new MoneyDto(subtotalAmt.subtract(discAmt), currency);

        return new CartResponse(cart.getId(), items, subtotal, discount, total,
                cart.getAppliedCoupon(), cart.getRedeemedPoints());
    }
}
