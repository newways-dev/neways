package com.kate.neways.cart;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class CartExceptionHandler {

    @ExceptionHandler(CartException.class)
    ProblemDetail handleCartError(CartException exception) {
        return ProblemDetail.forStatusAndDetail(exception.getStatus(), exception.getMessage());
    }
}
