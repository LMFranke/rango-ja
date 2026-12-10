package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

class PagFacilProcessor implements PaymentProcessor {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.015");

    @Override
    public PaymentResult process(PaymentRequest request) {
        Objects.requireNonNull(request, "Payment request cannot be null.");

        String shortId = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String transactionId = "PF-" + shortId;
        BigDecimal providerFee = request.amount()
                .multiply(FEE_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        return new PaymentResult(
                transactionId,
                request.orderId(),
                PagFacilFactory.PROVIDER_NAME,
                request.amount(),
                providerFee,
                LocalDateTime.now()
        );
    }
}