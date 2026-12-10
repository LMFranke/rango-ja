package br.udesc.ceavi.ppr.rangoja.payment.bancodovale;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;
import br.udesc.ceavi.ppr.rangoja.payment.ReceiptGenerator;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

class BancoDoValeReceiptGenerator implements ReceiptGenerator {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public String generate(PaymentRequest request, PaymentResult result) {
        Objects.requireNonNull(request, "Payment request cannot be null.");
        Objects.requireNonNull(result, "Payment result cannot be null.");
        if (!BancoDoValeFactory.PROVIDER_NAME.equals(result.providerName())) {
            throw new IllegalArgumentException(
                    "Incompatible payment result for Banco do Vale receipt generator: " + result.providerName()
            );
        }

        return String.format(
                """
                ==================================================
                      BANCO DO VALE S.A. - COMPROVANTE OFICIAL
                ==================================================
                NSU / Autenticação: %s
                Pedido Referência:  %s
                Titular / Cliente:  %s
                Valor Autorizado:   R$ %s
                Tarifa Bancária:    R$ %s
                Data da Captura:    %s
                Situação:           AUTORIZADO E CAPTURADO
                ==================================================""",
                result.transactionId(),
                request.orderId(),
                request.customerName(),
                result.amount(),
                result.providerFee(),
                result.processedAt().format(FORMATTER)
        );
    }
}