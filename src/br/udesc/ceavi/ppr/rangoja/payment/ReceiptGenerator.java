package br.udesc.ceavi.ppr.rangoja.payment;

public interface ReceiptGenerator {

    String generate(PaymentRequest request, PaymentResult result);
}