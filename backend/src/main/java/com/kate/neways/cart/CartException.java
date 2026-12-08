package com.kate.neways.cart;

import org.springframework.http.HttpStatus;

class CartException extends RuntimeException {

    private final HttpStatus status;

    CartException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    HttpStatus getStatus() {
        return status;
    }
}
