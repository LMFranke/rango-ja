package br.udesc.ceavi.ppr.rangoja.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record PaymentRequest(
        String orderId,
        String customerName,
        BigDecimal amount
) {

    public PaymentRequest {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be blank.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be blank.");
        }
        Objects.requireNonNull(amount, "Amount cannot be null.");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        orderId = orderId.trim();
        customerName = customerName.trim();
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
}