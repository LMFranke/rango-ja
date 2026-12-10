package br.udesc.ceavi.ppr.rangoja.payment;

import java.math.BigDecimal;
import java.util.Objects;

public record PaymentRequest(String orderId, BigDecimal amount) {

    public PaymentRequest {
        Objects.requireNonNull(orderId, "Order ID cannot be null.");
        Objects.requireNonNull(amount, "Amount cannot be null.");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }
}
