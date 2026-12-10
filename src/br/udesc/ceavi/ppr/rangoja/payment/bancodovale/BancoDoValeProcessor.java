package br.udesc.ceavi.ppr.rangoja.payment.bancodovale;

import br.udesc.ceavi.ppr.rangoja.payment.PaymentProcessor;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

class BancoDoValeProcessor implements PaymentProcessor {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.029");
    private static final BigDecimal FIXED_FEE = new BigDecimal("0.50");

    @Override
    public PaymentResult process(PaymentRequest request) {
        Objects.requireNonNull(request, "Payment request cannot be null.");

        String shortId = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String transactionId = "BV-" + shortId;
        BigDecimal providerFee = request.amount()
                .multiply(FEE_RATE)
                .add(FIXED_FEE)
                .setScale(2, RoundingMode.HALF_UP);

        return new PaymentResult(
                transactionId,
                request.orderId(),
                BancoDoValeFactory.PROVIDER_NAME,
                request.amount(),
                providerFee,
                LocalDateTime.now()
        );
    }
}