package br.udesc.ceavi.ppr.rangoja.payment;

public interface PaymentProviderFactory {

    PaymentProcessor createProcessor();

    ReceiptGenerator createReceiptGenerator();

    FraudValidator createFraudValidator();
}
