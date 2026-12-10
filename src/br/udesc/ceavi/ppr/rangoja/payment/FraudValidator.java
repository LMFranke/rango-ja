package br.udesc.ceavi.ppr.rangoja.payment;

public interface FraudValidator {

    FraudCheckResult validate(PaymentRequest request);
}