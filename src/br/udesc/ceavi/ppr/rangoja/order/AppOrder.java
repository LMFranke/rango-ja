package br.udesc.ceavi.ppr.rangoja.order;

import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.OrderItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public final class AppOrder extends Order {

    private final BigDecimal serviceFeeRate;

    AppOrder(
            String id,
            Customer customer,
            Restaurant restaurant,
            List<OrderItem> items,
            BigDecimal serviceFeeRate
    ) {
        super(id, customer, restaurant, items);
        this.serviceFeeRate = Objects.requireNonNull(serviceFeeRate, "Service fee rate cannot be null.");
    }

    public BigDecimal getServiceFeeRate() {
        return serviceFeeRate;
    }

    @Override
    public String getChannelName() {
        return "Aplicativo";
    }

    @Override
    public boolean requiresDelivery() {
        return true;
    }

    @Override
    public BigDecimal calculateChannelFee() {
        return calculateSubtotal()
                .multiply(serviceFeeRate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getChannelRuleSummary() {
        BigDecimal percentage = serviceFeeRate
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
        return String.format("Com entrega; taxa de serviço da plataforma de %s%% sobre o subtotal.", percentage);
    }
}

