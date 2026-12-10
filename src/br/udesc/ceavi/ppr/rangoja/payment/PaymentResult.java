package br.udesc.ceavi.ppr.rangoja.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public record PaymentResult(
        String transactionId,
        String orderId,
        String providerName,
        BigDecimal amount,
        BigDecimal providerFee,
        LocalDateTime processedAt
) {

    public PaymentResult {
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException("Transaction ID cannot be blank.");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be blank.");
        }
        if (providerName == null || providerName.isBlank()) {
            throw new IllegalArgumentException("Provider name cannot be blank.");
        }
        Objects.requireNonNull(amount, "Amount cannot be null.");
        Objects.requireNonNull(providerFee, "Provider fee cannot be null.");
        Objects.requireNonNull(processedAt, "Processed timestamp cannot be null.");

        transactionId = transactionId.trim();
        orderId = orderId.trim();
        providerName = providerName.trim();
        amount = amount.setScale(2, RoundingMode.HALF_UP);
        providerFee = providerFee.setScale(2, RoundingMode.HALF_UP);
    }
}