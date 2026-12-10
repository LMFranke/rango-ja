package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.FraudValidator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProviderFactory;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

public final class PagFacilFactory implements PaymentProviderFactory {

    public static final String PROVIDER_NAME = "PagFácil";

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public PaymentProcessor createProcessor() {
        return new PagFacilProcessor();
    }

    @Override
    public ReceiptGenerator createReceiptGenerator() {
        return new PagFacilReceiptGenerator();
    }

    @Override
    public FraudValidator createFraudValidator() {
        return new PagFacilFraudValidator();
    }
}