package com.kate.neways.cart;

import com.kate.neways.catalog.product.ProductVariant;
import com.kate.neways.catalog.product.ProductVariantRepository;
import com.kate.neways.catalog.product.VariantPriceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
class CartService {

    private static final int MAX_QUANTITY = 99;

    private final CartRepository cartRepository;
    private final CartItemRepository itemRepository;
    private final ProductVariantRepository variantRepository;
    private final VariantPriceRepository priceRepository;

    CartService(CartRepository cartRepository,
                CartItemRepository itemRepository,
                ProductVariantRepository variantRepository,
                VariantPriceRepository priceRepository) {
        this.cartRepository = cartRepository;
        this.itemRepository = itemRepository;
        this.variantRepository = variantRepository;
        this.priceRepository = priceRepository;
    }

    /** A visitor without a cart sees an empty one. Nothing is stored for just looking. */
    @Transactional(readOnly = true)
    CartResponse view(UUID token) {
        if (token == null) {
            return new CartResponse(List.of());
        }
        return cartRepository.findByToken(token)
                .map(this::toResponse)
                .orElseGet(() -> new CartResponse(List.of()));
    }

    /** Adds to the visitor's cart, creating the cart on the first item. */
    @Transactional
    CartChange add(UUID token, UUID variantId, int quantity) {
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new CartException(HttpStatus.NOT_FOUND, "Product variant not found: " + variantId));
        Cart cart = (token == null ? java.util.Optional.<Cart>empty() : cartRepository.findByToken(token))
                .orElseGet(() -> cartRepository.save(Cart.newGuestCart()));

        itemRepository.findById(new CartItemId(cart.getId(), variantId)).ifPresentOrElse(
                item -> {
                    int total = item.getQuantity() + quantity;
                    if (total > MAX_QUANTITY) {
                        throw new CartException(HttpStatus.BAD_REQUEST,
                                "At most " + MAX_QUANTITY + " of one item fit into the cart");
                    }
                    item.changeQuantity(total);
                },
                () -> itemRepository.save(new CartItem(cart, variant, quantity)));
        cart.touch();

        return new CartChange(cart.getToken(), toResponse(cart));
    }

    @Transactional
    CartResponse changeQuantity(UUID token, UUID variantId, int quantity) {
        Cart cart = existingCart(token);
        CartItem item = itemRepository.findById(new CartItemId(cart.getId(), variantId))
                .orElseThrow(() -> new CartException(HttpStatus.NOT_FOUND, "This item is not in the cart"));
        item.changeQuantity(quantity);
        cart.touch();
        return toResponse(cart);
    }

    /** Removing something that is not there is fine: the result is the same. */
    @Transactional
    CartResponse remove(UUID token, UUID variantId) {
        Cart cart = existingCart(token);
        itemRepository.findById(new CartItemId(cart.getId(), variantId)).ifPresent(itemRepository::delete);
        cart.touch();
        return toResponse(cart);
    }

    private Cart existingCart(UUID token) {
        if (token == null) {
            throw new CartException(HttpStatus.NOT_FOUND, "There is no cart yet");
        }
        return cartRepository.findByToken(token)
                .orElseThrow(() -> new CartException(HttpStatus.NOT_FOUND, "There is no cart yet"));
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItem> items = itemRepository.findByCartId(cart.getId());
        if (items.isEmpty()) {
            return new CartResponse(List.of());
        }

        List<UUID> variantIds = items.stream().map(item -> item.getVariant().getId()).toList();
        Map<UUID, Map<String, BigDecimal>> prices = priceRepository.findByVariantIds(variantIds).stream()
                .collect(Collectors.groupingBy(
                        price -> price.getId().variantId(),
                        Collectors.toMap(
                                price -> price.getId().currencyCode(),
                                price -> price.getAmount(),
                                (a, b) -> a,
                                TreeMap::new)));

        return new CartResponse(items.stream()
                .map(item -> {
                    ProductVariant variant = item.getVariant();
                    return new CartResponse.Item(
                            variant.getId(),
                            variant.getSku(),
                            variant.getProduct().getName(),
                            variant.getSize(),
                            variant.getColor(),
                            item.getQuantity(),
                            prices.getOrDefault(variant.getId(), Map.of()));
                })
                .toList());
    }

    record CartChange(UUID token, CartResponse cart) {
    }
}
