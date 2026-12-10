package br.udesc.ceavi.ppr.rangoja.payment;

public interface FraudValidator {

    boolean isApproved(PaymentRequest request);
}
