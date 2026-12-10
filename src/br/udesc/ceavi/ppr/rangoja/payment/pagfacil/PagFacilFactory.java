package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.FraudValidator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProviderFactory;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

public class PagFacilFactory implements PaymentProviderFactory {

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
