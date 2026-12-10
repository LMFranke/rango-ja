package br.udesc.ceavi.ppr.rangoja.payment;

import java.math.BigDecimal;

public record PaymentResult(String transactionId, String orderId, BigDecimal amount) {
}
