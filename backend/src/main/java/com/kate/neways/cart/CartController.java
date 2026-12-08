package com.kate.neways.cart;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
class CartController {

    private static final String COOKIE = "CART";
    private static final Duration COOKIE_LIFETIME = Duration.ofDays(30);

    private final CartService cartService;

    CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    CartResponse view(@CookieValue(name = COOKIE, required = false) String cookie) {
        return cartService.view(token(cookie));
    }

    @PostMapping("/items")
    CartResponse add(@CookieValue(name = COOKIE, required = false) String cookie,
                     @Valid @RequestBody AddCartItemRequest body,
                     HttpServletRequest request,
                     HttpServletResponse response) {
        CartService.CartChange change = cartService.add(token(cookie), body.variantId(), body.quantity());

        // Sent on every add, so the 30 days start again while the visitor keeps shopping.
        ResponseCookie cartCookie = ResponseCookie.from(COOKIE, change.token().toString())
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(COOKIE_LIFETIME)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cartCookie.toString());

        return change.cart();
    }

    @PutMapping("/items/{variantId}")
    CartResponse changeQuantity(@CookieValue(name = COOKIE, required = false) String cookie,
                                @PathVariable UUID variantId,
                                @Valid @RequestBody ChangeQuantityRequest body) {
        return cartService.changeQuantity(token(cookie), variantId, body.quantity());
    }

    @DeleteMapping("/items/{variantId}")
    CartResponse remove(@CookieValue(name = COOKIE, required = false) String cookie,
                        @PathVariable UUID variantId) {
        return cartService.remove(token(cookie), variantId);
    }

    /** A missing or broken cookie simply means "no cart", not an error. */
    private static UUID token(String cookie) {
        if (cookie == null) {
            return null;
        }
        try {
            return UUID.fromString(cookie);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
