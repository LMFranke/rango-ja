package br.udesc.ceavi.ppr.rangoja.payment;

import java.util.Objects;

public class PaymentService {

    private final String providerName;
    private final PaymentProcessor processor;
    private final ReceiptGenerator receiptGenerator;
    private final FraudValidator fraudValidator;

    public PaymentService(PaymentProviderFactory factory) {
        Objects.requireNonNull(factory, "Payment provider factory cannot be null.");
        this.providerName = factory.getProviderName();
        this.processor = factory.createProcessor();
        this.receiptGenerator = factory.createReceiptGenerator();
        this.fraudValidator = factory.createFraudValidator();
    }

    public String getProviderName() {
        return providerName;
    }

    public PaymentExecution pay(PaymentRequest request) {
        Objects.requireNonNull(request, "Payment request cannot be null.");

        FraudCheckResult fraudCheck = fraudValidator.validate(request);
        if (!fraudCheck.approved()) {
            return new PaymentExecution(providerName, fraudCheck, null, null);
        }

        PaymentResult result = processor.process(request);
        String receipt = receiptGenerator.generate(request, result);
        return new PaymentExecution(providerName, fraudCheck, result, receipt);
    }
}