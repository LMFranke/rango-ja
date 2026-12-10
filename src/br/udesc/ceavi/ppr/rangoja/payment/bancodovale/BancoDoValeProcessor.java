package br.udesc.ceavi.ppr.rangoja.payment.bancodovale;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;

import java.util.UUID;

class BancoDoValeProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(PaymentRequest request) {
        String transactionId = "BV-" + UUID.randomUUID();
        return new PaymentResult(transactionId, request.orderId(), request.amount());
    }
}
