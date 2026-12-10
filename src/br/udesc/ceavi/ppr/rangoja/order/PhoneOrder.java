package br.udesc.ceavi.ppr.rangoja.order;

import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.OrderItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public final class PhoneOrder extends Order {

    private final BigDecimal phoneServiceFee;

    PhoneOrder(
            String id,
            Customer customer,
            Restaurant restaurant,
            List<OrderItem> items,
            BigDecimal phoneServiceFee
    ) {
        super(id, customer, restaurant, items);
        this.phoneServiceFee = Objects.requireNonNull(phoneServiceFee, "Phone service fee cannot be null.")
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPhoneServiceFee() {
        return phoneServiceFee;
    }

    @Override
    public String getChannelName() {
        return "Telefone";
    }

    @Override
    public boolean requiresDelivery() {
        return true;
    }

    @Override
    public BigDecimal calculateChannelFee() {
        return phoneServiceFee;
    }

    @Override
    public String getChannelRuleSummary() {
        return String.format("Com entrega; taxa fixa de atendimento telefônico de R$ %s.", phoneServiceFee);
    }
}