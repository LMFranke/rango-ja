package br.udesc.ceavi.ppr.rangoja.payment.bancodovale;

import br.udesc.ceavi.ppr.rangoja.payment.FraudValidator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;

import java.math.BigDecimal;

class BancoDoValeFraudValidator implements FraudValidator {

    private static final BigDecimal LIMIT = new BigDecimal("1000.00");

    @Override
    public boolean isApproved(PaymentRequest request) {
        return request.amount().compareTo(LIMIT) <= 0;
    }
}
