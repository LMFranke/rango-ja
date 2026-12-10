package br.udesc.ceavi.ppr.rangoja.order;

import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.OrderItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class CounterOrder extends Order {

    CounterOrder(String id, Customer customer, Restaurant restaurant, List<OrderItem> items) {
        super(id, customer, restaurant, items);
    }

    @Override
    public String getChannelName() {
        return "Balcão";
    }

    @Override
    public boolean requiresDelivery() {
        return false;
    }

    @Override
    public BigDecimal calculateChannelFee() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getChannelRuleSummary() {
        return "Sem entrega (retirada no balcão) e isento de taxa de serviço.";
    }
}
