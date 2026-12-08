package com.kate.neways.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ChangeQuantityRequest(@Min(1) @Max(99) int quantity) {
}
