package br.udesc.ceavi.ppr.rangoja.payment;

public interface PaymentProviderFactory {

    String getProviderName();

    PaymentProcessor createProcessor();

    ReceiptGenerator createReceiptGenerator();

    FraudValidator createFraudValidator();
}