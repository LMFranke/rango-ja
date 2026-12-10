package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;

import java.util.UUID;

class PagFacilProcessor implements PaymentProcessor {

    @Override
    public PaymentResult process(PaymentRequest request) {
        String transactionId = "PF-" + UUID.randomUUID();
        return new PaymentResult(transactionId, request.orderId(), request.amount());
    }
}
