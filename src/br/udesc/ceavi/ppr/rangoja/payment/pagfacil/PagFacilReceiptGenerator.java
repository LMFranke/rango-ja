package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

class PagFacilReceiptGenerator implements ReceiptGenerator {

    @Override
    public String generate(PaymentResult result) {
        return String.format("Comprovante PagFácil | Pedido %s | R$ %.2f | Transação %s",
                result.orderId(), result.amount(), result.transactionId());
    }
}
