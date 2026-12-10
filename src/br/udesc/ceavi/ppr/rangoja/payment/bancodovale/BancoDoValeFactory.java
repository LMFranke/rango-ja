package br.udesc.ceavi.ppr.rangoja.payment.bancodovale;

import br.udesc.ceavi.ppr.rangoja.payment.FraudValidator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProviderFactory;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

public class BancoDoValeFactory implements PaymentProviderFactory {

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
