package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.FraudCheckResult;
import br.udesc.ceavi.ppr.rangoja.payment.FraudValidator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;

import java.math.BigDecimal;
import java.util.Objects;

class PagFacilFraudValidator implements FraudValidator {

    private static final BigDecimal LIMIT = new BigDecimal("500.00");

    @Override
    public FraudCheckResult validate(PaymentRequest request) {
        Objects.requireNonNull(request, "Payment request cannot be null.");

        if (request.amount().compareTo(LIMIT) > 0) {
            return new FraudCheckResult(
                    false,
                    String.format(
                            "Valor R$ %s excede o limite instantâneo da PagFácil (R$ %s).",
                            request.amount(),
                            LIMIT
                    )
            );
        }

        return new FraudCheckResult(
                true,
                "Transação instantânea aprovada pelo antifraude PagFácil."
        );
    }
}