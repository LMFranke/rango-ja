package br.udesc.ceavi.ppr.rangoja.payment;

public record FraudCheckResult(
        boolean approved,
        String reason
) {

    public FraudCheckResult {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Fraud check reason cannot be blank.");
        }
        reason = reason.trim();
    }
}