package br.udesc.ceavi.ppr.rangoja.payment;

public interface PaymentProcessor {

    PaymentResult process(PaymentRequest request);
}
