package br.udesc.ceavi.ppr.rangoja.payment.bancodovale;

import br.udesc.ceavi.ppr.rangoja.payment.FraudValidator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProviderFactory;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

public final class BancoDoValeFactory implements PaymentProviderFactory {

    public static final String PROVIDER_NAME = "Banco do Vale";

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public PaymentProcessor createProcessor() {
        return new BancoDoValeProcessor();
    }

    @Override
    public ReceiptGenerator createReceiptGenerator() {
        return new BancoDoValeReceiptGenerator();
    }

    @Override
    public FraudValidator createFraudValidator() {
        return new BancoDoValeFraudValidator();
    }
}