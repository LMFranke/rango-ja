package br.udesc.ceavi.ppr.rangoja.payment;

import java.util.Objects;
import java.util.Optional;

public record PaymentExecution(
        String providerName,
        FraudCheckResult fraudCheck,
        PaymentResult result,
        String receipt
) {

    public PaymentExecution {
        if (providerName == null || providerName.isBlank()) {
            throw new IllegalArgumentException("Provider name cannot be blank.");
        }
        Objects.requireNonNull(fraudCheck, "Fraud check result cannot be null.");
        providerName = providerName.trim();
    }

    public boolean isApproved() {
        return fraudCheck.approved() && result != null;
    }

    public Optional<PaymentResult> getResult() {
        return Optional.ofNullable(result);
    }

    public Optional<String> getReceipt() {
        return Optional.ofNullable(receipt);
    }
}