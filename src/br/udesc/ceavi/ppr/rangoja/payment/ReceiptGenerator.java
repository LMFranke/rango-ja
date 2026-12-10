package br.udesc.ceavi.ppr.rangoja.payment;

public interface ReceiptGenerator {

    String generate(PaymentResult result);
}
