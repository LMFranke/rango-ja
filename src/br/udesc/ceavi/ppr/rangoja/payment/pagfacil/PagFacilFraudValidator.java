package br.udesc.ceavi.ppr.rangoja.payment.pagfacil;

import br.udesc.ceavi.ppr.rangoja.payment.FraudValidator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;

import java.math.BigDecimal;

class PagFacilFraudValidator implements FraudValidator {

    private static final BigDecimal LIMIT = new BigDecimal("500.00");

    @Override
    public boolean isApproved(PaymentRequest request) {
        return request.amount().compareTo(LIMIT) <= 0;
    }
}
