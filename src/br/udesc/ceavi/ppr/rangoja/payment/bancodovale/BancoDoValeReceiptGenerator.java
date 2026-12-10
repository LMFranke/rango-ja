package br.udesc.ceavi.ppr.rangoja.payment.bancodovale;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

class BancoDoValeReceiptGenerator implements ReceiptGenerator {

    @Override
    public String generate(PaymentResult result) {
        return String.format("Comprovante Banco do Vale | Pedido %s | R$ %.2f | Transação %s",
                result.orderId(), result.amount(), result.transactionId());
    }
}
