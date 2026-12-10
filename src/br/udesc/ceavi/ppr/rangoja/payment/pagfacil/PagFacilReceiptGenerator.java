package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

class PagFacilReceiptGenerator implements ReceiptGenerator {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public String generate(PaymentRequest request, PaymentResult result) {
        Objects.requireNonNull(request, "Payment request cannot be null.");
        Objects.requireNonNull(result, "Payment result cannot be null.");
        if (!PagFacilFactory.PROVIDER_NAME.equals(result.providerName())) {
            throw new IllegalArgumentException(
                    "Incompatible payment result for PagFácil receipt generator: " + result.providerName()
            );
        }

        return String.format(
                """
                +------------------------------------------------+
                |          COMPROVANTE DIGITAL PAGFÁCIL          |
                +------------------------------------------------+
                | Transação:  %-34s |
                | Pedido:     %-34s |
                | Cliente:    %-34s |
                | Valor pago: R$ %-31s |
                | Taxa oper.: R$ %-31s |
                | Data/Hora:  %-34s |
                | Status:     APROVADO (LIQUIDAÇÃO INSTANTÂNEA)  |
                +------------------------------------------------+""",
                result.transactionId(),
                request.orderId(),
                request.customerName(),
                result.amount(),
                result.providerFee(),
                result.processedAt().format(FORMATTER)
        );
    }
}