package br.udesc.ceavi.ppr.rangoja.order;

import br.udesc.ceavi.ppr.rangoja.config.OrderIdGenerator;
import br.udesc.ceavi.ppr.rangoja.config.PlatformConfig;
import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.OrderItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;

import java.util.List;

public final class AppOrderCreator extends OrderCreator {

    public AppOrderCreator(PlatformConfig platformConfig, OrderIdGenerator orderIdGenerator) {
        super(platformConfig, orderIdGenerator);
    }

    @Override
    public String getChannelName() {
        return "Aplicativo";
    }

    @Override
    protected Order instantiateOrder(
            String orderId,
            Customer customer,
            Restaurant restaurant,
            List<OrderItem> items
    ) {
        return new AppOrder(
                orderId,
                customer,
                restaurant,
                items,
                getPlatformConfig().getServiceFeeRate()
        );
    }
}