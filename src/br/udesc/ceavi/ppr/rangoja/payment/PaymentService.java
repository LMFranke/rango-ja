package br.udesc.ceavi.ppr.rangoja.payment;

import java.util.Objects;

public class PaymentService {

    private final PaymentProcessor processor;
    private final ReceiptGenerator receiptGenerator;
    private final FraudValidator fraudValidator;

    public PaymentService(PaymentProviderFactory factory) {
        Objects.requireNonNull(factory, "Factory cannot be null.");
        this.processor = factory.createProcessor();
        this.receiptGenerator = factory.createReceiptGenerator();
        this.fraudValidator = factory.createFraudValidator();
    }

    public String pay(PaymentRequest request) {
        if (!fraudValidator.isApproved(request)) {
            throw new IllegalStateException("Pagamento recusado pela análise antifraude.");
        }
        return receiptGenerator.generate(processor.process(request));
    }
}
